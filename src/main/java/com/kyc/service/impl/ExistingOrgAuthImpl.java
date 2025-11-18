package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.core.config.AppProperties;
import com.kyc.core.enums.Status;
import com.kyc.core.enums.StorageType;
import com.kyc.core.logs.Logger;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.core.utils.FileHandler;
import com.kyc.model.Country;
import com.kyc.model.api.WebResponse;
import com.kyc.model.kyc.InternalJson;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.ProvinceSql;
import com.kyc.service.sql.SubscriberSql;
import com.kyc.validators.InputValidator;
import com.kyc.validators.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.bouncycastle.util.encoders.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.kyc.core.utils.CommonUtils.getClientIpAddr;

public class ExistingOrgAuthImpl {

    public static ResponseEntity<?> existingProceedAuthSigInfo(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            Map<String, Object> data = gson.fromJson(json, Map.class);
            String applicantName = (String) data.getOrDefault("name", "");
            String applicantNIC = (String) data.getOrDefault("nic", "");
            String applicantEmployeeId = (String) data.getOrDefault("emp", "");
            String applicantEmployeeDesignation = (String) data.getOrDefault("empDesignation", "");
            String applicantDOB = (String) data.getOrDefault("dob", "");
            String applicantGender = (String) data.getOrDefault("gender", "");
            String applicantAddressLine1 = (String) data.getOrDefault("addressLine1", "");
            String applicantAddressLine2 = (String) data.getOrDefault("addressLine2", "");
            String applicantCountry = (String) data.getOrDefault("Country", "");
            String applicantProvince = (String) data.getOrDefault("Province", "");
            String applicantCity = (String) data.getOrDefault("City", "");
            String applicantZipCode = (String) data.getOrDefault("ZipCode", "");

            // Validate Name
            ValidationResult nameValidation = InputValidator.validateName(applicantName);
            if (!nameValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(nameValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            applicantName = InputValidator.sanitizeName(applicantName);

            // Validate Gender
            ValidationResult genderValidation = InputValidator.validateGender(applicantGender);
            if (!genderValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(genderValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate Date of Birth with age requirement (convert from DDMMYYYY to DD-MM-YYYY format for validation)
            String formattedDOB = CommonUtils.formatDOB(applicantDOB);
            // Validate date of birth with minimum age requirement of 18 years
            ValidationResult dobValidation = InputValidator.validateDateOfBirthWithAge(formattedDOB, 18);
            if (!dobValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(dobValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate NIC
            ValidationResult nicValidation = InputValidator.validateNIC(applicantNIC);
            if (!nicValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(nicValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate Employee ID
            if (applicantEmployeeId == null || applicantEmployeeId.trim().isEmpty()) {
                response.setStatus(false);
                response.setMessage("Employee ID cannot be empty");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (applicantEmployeeId.trim().length() < 2 || applicantEmployeeId.trim().length() > 50) {
                response.setStatus(false);
                response.setMessage("Employee ID must be between 2 and 50 characters");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            applicantEmployeeId = applicantEmployeeId.trim();

            // Validate Employee Designation
            if (applicantEmployeeDesignation == null || applicantEmployeeDesignation.trim().isEmpty()) {
                response.setStatus(false);
                response.setMessage("Employee Designation cannot be empty");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (applicantEmployeeDesignation.trim().length() < 2 || applicantEmployeeDesignation.trim().length() > 100) {
                response.setStatus(false);
                response.setMessage("Employee Designation must be between 2 and 100 characters");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            applicantEmployeeDesignation = applicantEmployeeDesignation.trim();

            // Validate Address Line 1
            ValidationResult addressLine1Validation = InputValidator.validateAddress(applicantAddressLine1);
            if (!addressLine1Validation.isValid()) {
                response.setStatus(false);
                response.setMessage(addressLine1Validation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            applicantAddressLine1 = InputValidator.sanitizeAddress(applicantAddressLine1);

            // Validate Address Line 2
            ValidationResult addressLine2Validation = InputValidator.validateAddress(applicantAddressLine2);
            if (!addressLine2Validation.isValid()) {
                response.setStatus(false);
                response.setMessage(addressLine2Validation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            applicantAddressLine2 = InputValidator.sanitizeAddress(applicantAddressLine2);

            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setName(applicantName);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setEmpId(applicantEmployeeId);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setEmpDesignation(applicantEmployeeDesignation);
            // Fetch country details (name and code) from database using country ID
            Country countryDetails = ProvinceSql.fetchCountryById(applicantCountry);
            String countryName = countryDetails != null ? countryDetails.getCountryName() : applicantCountry;
            String countryCode = countryDetails != null ? countryDetails.getCountryCode() : "";

            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setNic(applicantNIC);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setDateOfBirth(CommonUtils.formatDOB(applicantDOB));
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setGender(applicantGender);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setAddressLine1(applicantAddressLine1);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setAddressLine2(applicantAddressLine2);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setCountry(countryName);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setCountryCode(countryCode);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setProvince(applicantProvince);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setCity(applicantCity);
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setPostalCode(applicantZipCode);

            SubscriberSql.updateSubscriberDetails(subscriberId, "name", applicantName);

            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            CommonSql.subscriberActivity(txnId, "existing-org-auth-sig-proof-docs", ipAddress, "UPDATE");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage("existing-org-auth-sig-proof-docs");
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-003");
            response.setMessage("Contact Admin Support");
            log.error("proceedAuthSigInfo", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> existingAuthSigProofDoc(String txn, HttpServletRequest httpServletRequest, Map<String, MultipartFile> files, Logger<Class<?>> log) {
        int kycId;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            if (files.isEmpty()) {
                response.setStatus(false);
                response.setMessage("No files uploaded.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);

            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                String fieldName = entry.getKey();
                MultipartFile file = entry.getValue();
                String filename = file.getOriginalFilename();
                long size = file.getSize();
                Map<String, Object> storeImg = FileHandler.saveFileConfig(httpServletRequest, "pdfs", Base64.toBase64String(file.getBytes()), "application/pdf");
                Object statusObj = storeImg.get("status");
                if (Status.Success.equals(statusObj)) {
                    String fileUrl = String.valueOf(storeImg.get("message"));
                    String fileType = String.valueOf(storeImg.get("type"));
                    // Store original filename in DisplayName to preserve it for pre-population
                    FileHandler.addFileDetailToJson(internalJson, fileType, fieldName, filename, fileUrl, "", "", "", "", "", "");
                } else {
                    String error = String.valueOf(storeImg.get("error"));
                    log.debug("File save failed: " + error, kycId);
                    response.setStatus(false);
                    response.setMessage("Failed to store Photo.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            CommonSql.subscriberActivity(txnId, "existing-org-video-recording", ipAddress, "UPDATE");
            response.setStatus(true);
            response.setMessage("Files uploaded successfully.");
            response.getDetails().getRedirectionDetails().setNextPage("existing-org-video-recording");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-005");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> existingSubmitAuthSigProofs(String transactionNumber, List<MultipartFile> files, List<String> fileDetails, String documentType, String identityNumber, String expiryDate, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(transactionNumber);
            int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            ResponseEntity<?> logicToHandleProofOfDocs = ProofOfDocsImpl.handleProofOfIdentity(kycId, response, kycGetJson, files, fileDetails, documentType, identityNumber, expiryDate, httpServletRequest, log);
            CommonSql.subscriberActivity(txnId, "existing-org-video-recording", ipAddress, "UPDATE");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage("existing-org-video-recording");
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-006");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> existingOrgForAuthVideoRecording(String txn, Map<String, String> json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = getClientIpAddr(httpServletRequest);
        try {
            String videoData = json.getOrDefault("data", "");
            String videoOtp = json.getOrDefault("videoOtp", "");
            String encVideoCode = json.getOrDefault("encVideoCode", "");
            String decryptCode = CodecUtils.AesDecrypt(encVideoCode, AppProperties.masProps().getAES_KEY());
            if (!videoOtp.equalsIgnoreCase(decryptCode)) {
                response.setStatus(false);
                response.setMessage("Invalid video Code.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            String videoExtension = CommonUtils.extractVideoExtension(videoData);
            if (!videoExtension.isEmpty()) {
                videoData = CommonUtils.extractBase64Content(videoData);
                Map<String, Object> storeVideo = FileHandler.saveFileConfig(httpServletRequest, "videos", videoData, "video/mp4");
                Object fileStatusObj = storeVideo.get("status");
                if (Status.Success.equals(fileStatusObj)) {
                    String fileUrl = String.valueOf(storeVideo.get("message"));
                    String fileType = String.valueOf(storeVideo.get("type"));
                    // Update video verification status
                    internalJson.getVerificationDetails().getVideo().setStatus(1);
                    internalJson.getVerificationDetails().getVideo().setIpAddress(ipAddress);
                    internalJson.getVerificationDetails().getVideo().setValidatedTime(DateTimeUtils.getIstTimeStamp());
                    FileHandler.addFileDetailToJson(internalJson, fileType, "video_recording", "Video", fileUrl, "", "", "", decryptCode, "", "");
                } else {
                    String error = String.valueOf(storeVideo.get("error"));
                    log.debug(error, kycId);
                    response.setStatus(false);
                    response.setMessage("Failed to store video.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                String getCurrentStep = CommonSql.subscriberActivity(txnId, "existing-org-auth-sig-pin-generation", ipAddress, "UPDATE");
                response.setStatus(true);
                response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            response.setStatus(false);
            response.setMessage("Something went wrong.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            log.error("SaveCapturedVideo", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-004");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> generatePinForAdditionalAuthSig(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String username = (String) data.getOrDefault("username", "");
            String pin = (String) data.getOrDefault("pin", "");
            String emailId = (String) data.getOrDefault("emailId", "");

            // Validate Username
            ValidationResult usernameValidation = InputValidator.validateUsername(username);
            if (!usernameValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(usernameValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            username = InputValidator.sanitizeUsername(username);

            // Validate PIN
            ValidationResult pinValidation = InputValidator.validatePIN(pin);
            if (!pinValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(pinValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);

            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            boolean usernameAvailable = CommonSql.isUsernameAvailableExcludingSubscriber(username, subscriberId);
            if (!usernameAvailable) {
                response.setStatus(false);
                response.setMessage("Username already exists. Please enter a different one.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            boolean emailValidationRequired = (boolean) fetchTxnConfig.getOrDefault("email_validation_required", "");

            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
            String emailFromDb = (String) fetchSubscriberDetails.getOrDefault("email", "");
            if (!emailFromDb.isBlank() && emailValidationRequired && internalJson.getVerificationDetails().getEmail().getStatus() != 1) {
                OtpTriggerServiceImpl.sendEmailLink(txnId, kycId, subscriberId, emailId, httpServletRequest, log);
                response.setStatus(false);
                response.setMessage("Verify your email address.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            } else if (emailFromDb.isBlank()) {
                response.setStatus(false);
                response.setMessage("Email cannot be empty.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            } else {
                internalJson.getVerificationDetails().getEmail().setStatus(1);
                internalJson.getVerificationDetails().getEmail().setValidatedTime(DateTimeUtils.getCurrentDateTime());
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            }
            internalJson.getAdditionalData().setUsername(username);
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            SubscriberSql.updateSubscriberDetails(subscriberId, "credentials", username, CodecUtils.sha256(pin));
            String getCurrentStep = CommonSql.subscriberActivity(txnId, "existing-org-auth-consent-check", ipAddress, "UPDATE");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-052");
            response.setMessage("Contact Admin Support");
            log.error("generatePin", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getConsentPdfForExistingOrgAuth(String txn, HttpServletRequest httpServletRequest) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int workflowId = (int) fetchBaseData.getOrDefault("workflowId", 0);
//            String pdfB64 = CommonUtils.loadPdfTemplate("pdf_templates/LPPL_Privacy_Notice_LankaSign_V1.0.pdf");
            Map<String, Object> configInfo = CommonSql.fetchWorkFlowConfigData(workflowId);
            String consentPdf = (String) configInfo.getOrDefault("consent_check_pdf", "");
            String pdfB64Path = AppProperties.masProps().getBASE_PATH_KYC() + File.separator + "contents" + File.separator + "consent_pdfs" + File.separator + consentPdf;
            byte[] array_1 = Files.readAllBytes(new File(pdfB64Path).toPath());
            String pdfB64 = Base64.toBase64String(array_1);
            response.setStatus(true);
            additionalDetails.put("pdfB64", pdfB64);
            response.getDetails().setAdditionalDetails(additionalDetails);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-007");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> submitConsentPageForExistingOrgAuth(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
            String emailFromDb = (String) fetchSubscriberDetails.getOrDefault("email", "");
            if (internalJson.getVerificationDetails().getEmail().getStatus() != 1) {
                OtpTriggerServiceImpl.sendEmailLink(txnId, kycId, subscriberId, emailFromDb, httpServletRequest, log);
                response.setStatus(false);
                response.setMessage("Verify your email address.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int workflowId = (int) fetchBaseData.getOrDefault("workflowId", 0);
            Map<String, Object> configInfo = CommonSql.fetchWorkFlowConfigData(workflowId);
            String consentPdf = (String) configInfo.getOrDefault("consent_check_pdf", "");
            String pdfB64Path = AppProperties.masProps().getBASE_PATH_KYC() + File.separator + "contents" + File.separator + "consent_pdfs" + File.separator + consentPdf;
            String link = CommonUtils.generateLink(httpServletRequest, pdfB64Path, StorageType.FILE_SYSTEM);
            internalJson.getKycDetails().getOrganizationApplicantDetails().setConsentPdf(link);
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            response.getDetails().getRedirectionDetails().setNextPage("success");
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-007");
            response.setMessage("Contact Admin Support");
            log.error("applicant-information", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

}
