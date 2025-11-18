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
import com.kyc.service.sql.DocsSql;
import com.kyc.service.sql.OrganizationSql;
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
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.kyc.core.utils.CommonUtils.getClientIpAddr;

public class OrgEnrollImpl {

    public static ResponseEntity<?> loadOrgEnroll(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            String orgName = (String) fetchTxnConfig.getOrDefault("org_name", "");

            response.setStatus(true);
            additionalResp.put("orgName", orgName);
            response.getDetails().setAdditionalDetails(additionalResp);
        } catch (Exception e) {
            log.error("loadOrgEnroll", "", e);
            response.setErrorCode("ERR-048");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> proceedOrgEnroll(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String orgName = (String) data.getOrDefault("orgName", "");
            String orgRegno = (String) data.getOrDefault("orgRegno", "");
            String orgAddress = (String) data.getOrDefault("orgAddress", "");
            String orgAddress2 = (String) data.getOrDefault("orgAddress2", "");
            String orgTin = (String) data.getOrDefault("orgTin", "");
            String orgVat = (String) data.getOrDefault("orgVat", "");
            String orgBrNumber = (String) data.getOrDefault("orgBrNumber", "");
            String orgCountry = (String) data.getOrDefault("Country", "");
            String orgProvince = (String) data.getOrDefault("Province", "");
            String orgCity = (String) data.getOrDefault("City", "");
            String orgZipCode = (String) data.getOrDefault("ZipCode", "");

            // Sanitize inputs
            orgName = InputValidator.sanitizeOrganizationName(orgName);
            orgRegno = InputValidator.sanitizeAlphanumeric(orgRegno);
            orgAddress = InputValidator.sanitizeAddress(orgAddress);
            orgAddress2 = InputValidator.sanitizeAddress(orgAddress2);
            orgTin = InputValidator.sanitizeAlphanumeric(orgTin);
            orgVat = InputValidator.sanitizeAlphanumeric(orgVat);
            orgBrNumber = InputValidator.sanitizeAlphanumeric(orgBrNumber);
            orgCity = InputValidator.sanitizeCity(orgCity);
            orgZipCode = InputValidator.sanitizeAlphanumeric(orgZipCode);

            // Validate Organization Name (mandatory)
            ValidationResult orgNameValidation = InputValidator.validateOrganizationName(orgName);
            if (!orgNameValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(orgNameValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate Organization Registration No (mandatory)
            ValidationResult orgRegnoValidation = InputValidator.validateOrganizationRegNo(orgRegno);
            if (!orgRegnoValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(orgRegnoValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate TIN (if provided)
            if (!orgTin.isEmpty()) {
                ValidationResult tinValidation = InputValidator.validateTIN(orgTin);
                if (!tinValidation.isValid()) {
                    response.setStatus(false);
                    response.setMessage(tinValidation.getMessage());
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }

            // Validate VAT (if provided)
            if (!orgVat.isEmpty()) {
                ValidationResult vatValidation = InputValidator.validateVAT(orgVat);
                if (!vatValidation.isValid()) {
                    response.setStatus(false);
                    response.setMessage(vatValidation.getMessage());
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }

            // Validate BR Number (if provided)
            if (!orgBrNumber.isEmpty()) {
                ValidationResult brNumberValidation = InputValidator.validateBRNumber(orgBrNumber);
                if (!brNumberValidation.isValid()) {
                    response.setStatus(false);
                    response.setMessage(brNumberValidation.getMessage());
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }

            // Validate Address (mandatory)
            ValidationResult addressValidation = InputValidator.validateAddress(orgAddress);
            if (!addressValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(addressValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate City (mandatory)
            ValidationResult cityValidation = InputValidator.validateCity(orgCity);
            if (!cityValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(cityValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate Zip Code (mandatory)
            ValidationResult zipCodeValidation = InputValidator.validateZipCode(orgZipCode);
            if (!zipCodeValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(zipCodeValidation.getMessage());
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
            int existingOrgId = (int) fetchBaseData.getOrDefault("orgId", 0);
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            String orgNameFromDb = (String) fetchTxnConfig.getOrDefault("org_name", "");

//            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
//            int orgStatus = (int) fetchOrgDetails.getOrDefault("organizationStatus", 0);
//            String orgStatusMsg = (String) fetchOrgDetails.getOrDefault("orgStatusMsg", "");
//            if (orgStatus == 1 || orgStatus == 3) { // Organization Pending or organization Rejected
//                response.setStatus(false);
//                response.setMessage(orgStatusMsg);
//                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
//            }

            if (!orgNameFromDb.isBlank() && !orgNameFromDb.equalsIgnoreCase(orgName)) {
                response.setStatus(false);
                response.setMessage("Invalid Org Name.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
            internalJson.getKycDetails().getOrganizationDetails().setOrgName(orgName);
            internalJson.getKycDetails().getOrganizationDetails().setOrgRegNo(orgRegno);
            internalJson.getKycDetails().getOrganizationDetails().setAddressLine1(orgAddress);
            internalJson.getKycDetails().getOrganizationDetails().setAddressLine2(orgAddress2);
            internalJson.getKycDetails().getOrganizationDetails().setCountry(orgCity);
            internalJson.getKycDetails().getOrganizationDetails().setProvince(orgProvince);
            internalJson.getKycDetails().getOrganizationDetails().setCity(orgCity);
            internalJson.getKycDetails().getOrganizationDetails().setPostalCode(orgZipCode);
            internalJson.getKycDetails().getOrganizationDetails().setNic(orgTin);

            // Check if organization already exists in this session
            if (existingOrgId > 0) {
                // Organization already exists for this session, skip saving and continue
                response.setStatus(true);
                additionalResp.put("orgId", existingOrgId);
                response.getDetails().setAdditionalDetails(additionalResp);
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                CommonSql.subscriberActivity(txnId, "org-selection", ipAddress, "UPDATE");
                response.getDetails().getRedirectionDetails().setNextPage("org-selection");
            } else {
                // New organization, proceed with saving
                Map<String, Object> input = new HashMap<>();
                input.put("organization_name", orgName);
                input.put("address", orgAddress);
                input.put("city", orgCity);
                input.put("state", orgProvince);
                input.put("postal_code", orgZipCode);
                input.put("tin", orgTin);
                input.put("br_number", orgBrNumber);
                input.put("incorporation_date", LocalDate.now());
                input.put("is_active", true);
                input.put("status", 1);
                input.put("created_ip", ipAddress);

                Map<String, Object> res = OrganizationSql.saveOrganization(input);
                int status = (int) res.getOrDefault("status", 0);
                if (status == 0) {
                    String message = "Organization Exists.";
                    response.setStatus(false);
                    response.setMessage(message);
                } else {
                    int orgId = (int) res.getOrDefault("orgId", 0);
                    SubscriberSql.updateSubscriberDetails(subscriberId, "role_org", "1", String.valueOf(orgId));
                    response.setStatus(true);
                    additionalResp.put("orgId", orgId);
                    response.getDetails().setAdditionalDetails(additionalResp);
                    CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                    CommonSql.subscriberActivity(txnId, "org-selection", ipAddress, "UPDATE");
                    response.getDetails().getRedirectionDetails().setNextPage("org-selection");
                }
            }
        } catch (Exception e) {
            log.error("proceedOrgEnroll", "", e);
            response.setErrorCode("ERR-015");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> loadOrgTypes(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            Map<Integer, String> orgTypes = OrganizationSql.getOrgTypes();

            response.setStatus(true);
            additionalResp.put("orgTypes", orgTypes);
            response.getDetails().setAdditionalDetails(additionalResp);
        } catch (Exception e) {
            log.error("loadOrgTypes", "", e);
            response.setErrorCode("ERR-016");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> saveOrgType(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String orgType = (String) data.getOrDefault("orgType", "");

            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int orgId = (int) fetchBaseData.getOrDefault("orgId", 0);
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
            boolean exists = OrganizationSql.checkOrgTypeAvailability(CommonUtils.safeParseInt(orgType));
            if (!orgType.isBlank() && exists) {
                // Get the current organization type to check if it's changing
                String currentOrgType = internalJson.getKycDetails().getOrganizationDetails().getOrgType();
                String newOrgTypeName = OrganizationSql.getOrgTypeNameById(CommonUtils.safeParseInt(orgType));

                // If organization type is changing, clear all org-docs related FileDetails
                if (currentOrgType != null && !currentOrgType.equals(newOrgTypeName)) {
                    // Get the previous organization type's custom fields to identify which FileDetails to clear
                    Map<String, Object> currentOrgDetails = OrganizationSql.fetchOrgDetailsWithId(orgId);
                    int currentOrgTypeId = (int) currentOrgDetails.getOrDefault("organizationType", 0);

                    if (currentOrgTypeId > 0) {
                        Map<Integer, Map<String, List<Map<String, String>>>> currentDocsListMap = OrganizationSql.getOrgDocsList(currentOrgTypeId);
                        Map<String, List<Map<String, String>>> currentDocsData = currentDocsListMap.values().stream()
                                .findFirst()
                                .orElse(Collections.emptyMap());
                        List<Map<String, String>> currentUploadFields = currentDocsData.getOrDefault("uploadsFields", Collections.emptyList());

                        // Collect all field names that should be cleared
                        List<String> fieldNamesToClear = new ArrayList<>();
                        for (Map<String, String> field : currentUploadFields) {
                            String fieldName = field.get("name");
                            if (fieldName != null && !fieldName.isEmpty()) {
                                fieldNamesToClear.add(fieldName);
                            }
                        }

                        // Check document verification status
                        int documentVerificationStatus = 0;
                        try {
                            InternalJson.VerificationDetails.CommonVerifyDetails documentVerification = internalJson.getVerificationDetails().getDocument();
                            if (documentVerification != null) {
                                documentVerificationStatus = documentVerification.getStatus();
                            }
                        } catch (Exception e) {
                            documentVerificationStatus = 0;
                        }

                        // Clear file details based on verification status
                        if (!fieldNamesToClear.isEmpty()) {
                            List<InternalJson.FileObject> fileDetails = internalJson.getFileDetails();

                            if (documentVerificationStatus == 0) {
                                // Document is not verified, completely remove the file objects
                                fileDetails.removeIf(fileObj ->
                                    "1".equals(fileObj.getIsActiveStatus()) && fieldNamesToClear.contains(fileObj.getIdentifier())
                                );
                            } else {
                                // Document is verified, deactivate them (create history)
                                for (InternalJson.FileObject fileObj : fileDetails) {
                                    if ("1".equals(fileObj.getIsActiveStatus()) && fieldNamesToClear.contains(fileObj.getIdentifier())) {
                                        fileObj.setIsActiveStatus("0");
                                    }
                                }
                            }
                        }

                        // Also clear TIN, VAT, and AdditionalDetails since these are org-docs specific
                        internalJson.getKycDetails().getOrganizationDetails().setTin("");
                        internalJson.getKycDetails().getOrganizationDetails().setVat("");
                        internalJson.getKycDetails().getOrganizationDetails().setAdditionalDetails(Collections.emptyList());
                    }
                }

                // Update the organization type
                OrganizationSql.updateOrganizationType(orgId, CommonUtils.safeParseInt(orgType));
                internalJson.getKycDetails().getOrganizationDetails().setOrgType(newOrgTypeName);
                response.setStatus(true);
                additionalResp.put("orgId", orgId);
                response.getDetails().setAdditionalDetails(additionalResp);
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                CommonSql.subscriberActivity(txnId, "org-docs", ipAddress, "UPDATE");
                response.getDetails().getRedirectionDetails().setNextPage("org-docs");
            } else {
                response.setStatus(false);
                response.setMessage("Invalid OrgType.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (Exception e) {
            log.error("saveOrgType", "", e);
            response.setErrorCode("ERR-017");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> loadOrgDocTypes(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(gson.toJson(response));
            }
            int orgId = (int) fetchBaseData.getOrDefault("orgId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithId(orgId);
            int organizationTypeId = (int) fetchOrgDetails.getOrDefault("organizationType", 0);
            Map<Integer, Map<String, List<Map<String, String>>>> docsListMap = OrganizationSql.getOrgDocsList(organizationTypeId);
            Map<String, List<Map<String, String>>> docsData = docsListMap.values().stream()
                    .findFirst()
                    .orElse(Collections.emptyMap());
            List<Map<String, String>> textFields = docsData.getOrDefault("textFields", Collections.emptyList());
            List<Map<String, String>> uploadsFields = docsData.getOrDefault("uploadsFields", Collections.emptyList());
            additionalResp.put("textFields", textFields);
            additionalResp.put("uploadsFields", uploadsFields);
            additionalResp.put("orgId", orgId);
            response.setStatus(true);
            response.getDetails().setAdditionalDetails(additionalResp);
            if (uploadsFields.isEmpty() && textFields.isEmpty()) {
                CommonSql.subscriberActivity(txnId, "org-mandate", ipAddress, "UPDATE");
                response.getDetails().getRedirectionDetails().setNextPage("org-mandate");
            }
        } catch (Exception e) {
            log.error("loadOrgDoctypes", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-018");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> uploadOrgDocs(String txn, HttpServletRequest httpServletRequest, Map<String, String> textFields, Map<String, MultipartFile> files, Logger<Class<?>> log) {
        int kycId;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        // File size limit: 5MB
        final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB in bytes
        final long MIN_FILE_SIZE = 10 * 1024; // 10KB in bytes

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
            int orgId = (int) fetchBaseData.getOrDefault("orgId", 0);

            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            // Get organization type to determine required fields
            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithId(orgId);
            int organizationTypeId = (int) fetchOrgDetails.getOrDefault("organizationType", 0);
            Map<Integer, Map<String, List<Map<String, String>>>> docsListMap = OrganizationSql.getOrgDocsList(organizationTypeId);
            Map<String, List<Map<String, String>>> docsData = docsListMap.values().stream()
                    .findFirst()
                    .orElse(Collections.emptyMap());
            List<Map<String, String>> uploadFieldsConfig = docsData.getOrDefault("uploadsFields", Collections.emptyList());

            // Check if files are provided or if user has existing files (pre-fill scenario)
            if (files == null || files.isEmpty()) {
                // No new files uploaded, check if all mandatory fields have existing files
                boolean allMandatoryFieldsHaveFiles = true;
                for (Map<String, String> fieldConfig : uploadFieldsConfig) {
                    String fieldName = fieldConfig.get("name");
                    boolean isMandatory = "true".equalsIgnoreCase(fieldConfig.get("isMandatory"));

                    if (isMandatory) {
                        boolean fileExists = internalJson.getFileDetails().stream()
                                .anyMatch(file -> fieldName.equals(file.getIdentifier()) && "1".equals(file.getIsActiveStatus()));
                        if (!fileExists) {
                            allMandatoryFieldsHaveFiles = false;
                            break;
                        }
                    }
                }

                if (!allMandatoryFieldsHaveFiles) {
                    response.setStatus(false);
                    response.setMessage("No files uploaded. All mandatory documents are required.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                // All mandatory files exist from pre-fill, proceed without uploading new files
            }

            // Validate and process text fields
            if (textFields != null && !textFields.isEmpty()) {
                for (Map.Entry<String, String> entry : textFields.entrySet()) {
                    String fieldName = entry.getKey();
                    String fieldValue = entry.getValue();

                    // Sanitize input
                    fieldValue = InputValidator.sanitizeAlphanumeric(fieldValue);

                    // Validate based on field type
                    if (fieldName.equalsIgnoreCase("tin")) {
                        ValidationResult tinValidation = InputValidator.validateTIN(fieldValue);
                        if (!tinValidation.isValid()) {
                            response.setStatus(false);
                            response.setMessage(tinValidation.getMessage());
                            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }
                        internalJson.getKycDetails().getOrganizationDetails().setTin(fieldValue);
                    } else if (fieldName.equalsIgnoreCase("vat")) {
                        ValidationResult vatValidation = InputValidator.validateVAT(fieldValue);
                        if (!vatValidation.isValid()) {
                            response.setStatus(false);
                            response.setMessage(vatValidation.getMessage());
                            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }
                        internalJson.getKycDetails().getOrganizationDetails().setVat(fieldValue);
                    } else {
                        // General validation for other text fields
                        if (fieldValue.trim().isEmpty()) {
                            response.setStatus(false);
                            response.setMessage(fieldName + " cannot be empty");
                            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }
                        if (fieldValue.length() < 3) {
                            response.setStatus(false);
                            response.setMessage(fieldName + " must be at least 3 characters long");
                            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }
                        if (fieldValue.length() > 100) {
                            response.setStatus(false);
                            response.setMessage(fieldName + " must not exceed 100 characters");
                            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }
                        internalJson.getKycDetails().getOrganizationDetails().setAdditionalDetails(List.of(textFields));
                    }
                }
            }

            // Validate and process file uploads (only if new files were provided)
            if (files != null && !files.isEmpty()) {
                for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                    String fieldName = entry.getKey();
                    MultipartFile file = entry.getValue();
                    String filename = file.getOriginalFilename();
                    long size = file.getSize();

                // Validate file is not empty
                if (file.isEmpty()) {
                    response.setStatus(false);
                    response.setMessage("File " + fieldName + " is empty. Please upload a valid document.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file size - minimum 10KB
                if (size < MIN_FILE_SIZE) {
                    response.setStatus(false);
                    response.setMessage("File " + fieldName + " is too small. Please upload a valid document (minimum 10KB).");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file size - maximum 5MB
                if (size > MAX_FILE_SIZE) {
                    response.setStatus(false);
                    response.setMessage("File " + fieldName + " exceeds maximum size limit of 5MB. Current size: " + (size / (1024 * 1024)) + "MB");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file type - must be PDF
                String contentType = file.getContentType();
                if (contentType == null || !contentType.equals("application/pdf")) {
                    response.setStatus(false);
                    response.setMessage("File " + fieldName + " must be a PDF document. Uploaded file type: " + contentType);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate filename extension
                if (filename != null && !filename.toLowerCase().endsWith(".pdf")) {
                    response.setStatus(false);
                    response.setMessage("File " + fieldName + " must have .pdf extension");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Verify document identifier exists in database
                boolean verifyDocIdentifier = DocsSql.checkDocIdentifier(fieldName);
                if (!verifyDocIdentifier) {
                    response.setStatus(false);
                    response.setMessage("Invalid DocumentType: " + fieldName);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Store the file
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
                    response.setMessage("Failed to store document: " + fieldName);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                }
            }
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            CommonSql.subscriberActivity(txnId, "org-mandate", ipAddress, "UPDATE");
            response.setStatus(true);

            // Set appropriate message based on whether new files were uploaded
            if (files != null && !files.isEmpty()) {
                response.setMessage("Files uploaded successfully.");
            } else {
                response.setMessage("Documents verified successfully.");
            }

            response.getDetails().getRedirectionDetails().setNextPage("org-mandate");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-019");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> loadOrgMandateDoc(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            int orgId = (int) fetchBaseData.getOrDefault("orgId", 0);

            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithId(orgId);
            int organizationTypeId = (int) fetchOrgDetails.getOrDefault("organizationType", 0);
            Map<String, String> getMandateDocsTemplates = OrganizationSql.getMandateDocsTemplates(organizationTypeId);
            String boardResolutionTemplate = getMandateDocsTemplates.getOrDefault("board_resolution_doc", "");


            String templatePath = AppProperties.masProps().getBASE_PATH_KYC() + File.separator + "contents" + File.separator + "docs" + File.separator + boardResolutionTemplate + ".pdf";
            byte[] fileBytes = Files.readAllBytes(Paths.get(templatePath));

            additionalResp.put("boardResolutionTemplate", Base64.toBase64String(fileBytes));
            additionalResp.put("orgId", orgId);
            response.setStatus(true);
            response.getDetails().setAdditionalDetails(additionalResp);
        } catch (Exception e) {
            log.error("loadOrgMandateDoc", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-020");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> submitOrgMandateDoc(String txn, HttpServletRequest httpServletRequest, Map<String, MultipartFile> files, Logger<Class<?>> log) {
        int kycId;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        // File size limit: 5MB
        final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB in bytes
        final long MIN_FILE_SIZE = 10 * 1024; // 10KB in bytes

        try {
            if (files == null || files.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Upload Document is required. Please upload the signed document.");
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

                // Validate file is not empty
                if (file.isEmpty()) {
                    response.setStatus(false);
                    response.setMessage("Upload Document is empty. Please upload a valid document.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file size - minimum 10KB
                if (size < MIN_FILE_SIZE) {
                    response.setStatus(false);
                    response.setMessage("Upload Document is too small. Please upload a valid document (minimum 10KB).");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file size - maximum 5MB
                if (size > MAX_FILE_SIZE) {
                    response.setStatus(false);
                    response.setMessage("Upload Document exceeds maximum size limit of 5MB. Current size: " + (size / (1024 * 1024)) + "MB");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file type - must be PDF
                String contentType = file.getContentType();
                if (contentType == null || !contentType.equals("application/pdf")) {
                    response.setStatus(false);
                    response.setMessage("Upload Document must be a PDF file. Uploaded file type: " + contentType);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate filename extension
                if (filename != null && !filename.toLowerCase().endsWith(".pdf")) {
                    response.setStatus(false);
                    response.setMessage("Upload Document must have .pdf extension");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Verify document identifier exists in database
                boolean verifyDocIdentifier = DocsSql.checkDocIdentifier(fieldName);
                if (!verifyDocIdentifier) {
                    response.setStatus(false);
                    response.setMessage("Invalid DocumentType: " + fieldName);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Store the file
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
                    response.setMessage("Failed to store document.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            CommonSql.subscriberActivity(txnId, "org-terms-conditions", ipAddress, "UPDATE");
            response.setStatus(true);
            response.setMessage("Files uploaded successfully.");
            response.getDetails().getRedirectionDetails().setNextPage("org-terms-conditions");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));

        } catch (Exception e) {

            response.setStatus(false);
            response.setErrorCode("ERR-021");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> loadOrgTermsConditionsDoc(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            int orgId = (int) fetchBaseData.getOrDefault("orgId", 0);

            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithId(orgId);
            int organizationTypeId = (int) fetchOrgDetails.getOrDefault("organizationType", 0);
            Map<String, String> getMandateDocsTemplates = OrganizationSql.getMandateDocsTemplates(organizationTypeId);
            String termsConditionsTemplate = getMandateDocsTemplates.getOrDefault("terms_conditions_doc", "");


            String templatePath = AppProperties.masProps().getBASE_PATH_KYC() + File.separator + "contents" + File.separator + "docs" + File.separator + termsConditionsTemplate + ".pdf";
            byte[] fileBytes = Files.readAllBytes(Paths.get(templatePath));

            additionalResp.put("termsConditionsTemplate", Base64.toBase64String(fileBytes));
            additionalResp.put("orgId", orgId);
            response.setStatus(true);
            response.getDetails().setAdditionalDetails(additionalResp);
        } catch (Exception e) {
            log.error("loadOrgTermsConditionsDoc", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-022");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> submitOrgTermsConditionsDoc(String txn, HttpServletRequest httpServletRequest, Map<String, MultipartFile> files, Logger<Class<?>> log) {
        int kycId;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        // File size limit: 5MB
        final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB in bytes
        final long MIN_FILE_SIZE = 10 * 1024; // 10KB in bytes

        try {
            if (files == null || files.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Upload Document is required. Please upload the signed Terms & Conditions document.");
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

                // Validate file is not empty
                if (file.isEmpty()) {
                    response.setStatus(false);
                    response.setMessage("Upload Document is empty. Please upload a valid document.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file size - minimum 10KB
                if (size < MIN_FILE_SIZE) {
                    response.setStatus(false);
                    response.setMessage("Upload Document is too small. Please upload a valid document (minimum 10KB).");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file size - maximum 5MB
                if (size > MAX_FILE_SIZE) {
                    response.setStatus(false);
                    response.setMessage("Upload Document exceeds maximum size limit of 5MB. Current size: " + (size / (1024 * 1024)) + "MB");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate file type - must be PDF
                String contentType = file.getContentType();
                if (contentType == null || !contentType.equals("application/pdf")) {
                    response.setStatus(false);
                    response.setMessage("Upload Document must be a PDF file. Uploaded file type: " + contentType);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Validate filename extension
                if (filename != null && !filename.toLowerCase().endsWith(".pdf")) {
                    response.setStatus(false);
                    response.setMessage("Upload Document must have .pdf extension");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Verify document identifier exists in database
                boolean verifyDocIdentifier = DocsSql.checkDocIdentifier(fieldName);
                if (!verifyDocIdentifier) {
                    response.setStatus(false);
                    response.setMessage("Invalid DocumentType: " + fieldName);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Store the file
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
                    response.setMessage("Failed to store document.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
            CommonSql.subscriberActivity(txnId, "org-auth-signatory-enroll", ipAddress, "UPDATE");
            response.setStatus(true);
            response.setMessage("Files uploaded successfully.");
            response.getDetails().getRedirectionDetails().setNextPage("org-auth-signatory-enroll");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-023");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> proceedAuthSigInfo(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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
            String applicantEmployeeIdDesignation = (String) data.getOrDefault("empDesignation", "");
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

            // Validate Employee Designation
            if (applicantEmployeeIdDesignation == null || applicantEmployeeIdDesignation.trim().isEmpty()) {
                response.setStatus(false);
                response.setMessage("Employee Designation cannot be empty");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (applicantEmployeeIdDesignation.trim().length() < 2 || applicantEmployeeIdDesignation.trim().length() > 100) {
                response.setStatus(false);
                response.setMessage("Employee Designation must be between 2 and 100 characters");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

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
            internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().setEmpDesignation(applicantEmployeeIdDesignation);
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
            CommonSql.subscriberActivity(txnId, "org-auth-signatory-docs", ipAddress, "UPDATE");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage("org-auth-signatory-docs");
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-024");
            response.setMessage("Contact Admin Support");
            log.error("proceedAuthSigInfo", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> uploadAuthSigDocs(String transactionNumber, List<MultipartFile> files, List<String> fileDetails, String documentType, String identityNumber, String expiryDate, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(transactionNumber);
            int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            ResponseEntity<?> logicToHandleProofOfDocs = ProofOfDocsImpl.handleProofOfIdentity(kycId, response, kycGetJson, files, fileDetails, documentType, identityNumber, expiryDate, httpServletRequest, log);
            CommonSql.subscriberActivity(txnId, "org-video-recording", ipAddress, "UPDATE");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage("org-video-recording");
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-025");
            response.setMessage("Contact Admin Support");
            response.setMessage(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> authSigProofDoc(String txn, HttpServletRequest httpServletRequest, Map<String, MultipartFile> files, Logger<Class<?>> log) {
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
                boolean verifyDocIdentifier = DocsSql.checkDocIdentifier(fieldName);
                if (!verifyDocIdentifier) {
                    response.setStatus(false);
                    response.setMessage("Invalid DocumentType: " + filename);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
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
            CommonSql.subscriberActivity(txnId, "org-video-recording", ipAddress, "UPDATE");
            response.setStatus(true);
            response.setMessage("Files uploaded successfully.");
            response.getDetails().getRedirectionDetails().setNextPage("org-video-recording");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-026");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> proceedVideoRecordingForOrgAuth(String txn, Map<String, String> json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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
                    FileHandler.addFileDetailToJson(internalJson, fileType, "video_recording", "Video", fileUrl, "", "", "", decryptCode, "", "");
                    // Update video verification status
                    internalJson.getVerificationDetails().getVideo().setStatus(1);
                    internalJson.getVerificationDetails().getVideo().setIpAddress(ipAddress);
                    internalJson.getVerificationDetails().getVideo().setValidatedTime(DateTimeUtils.getIstTimeStamp());
                } else {
                    String error = String.valueOf(storeVideo.get("error"));
                    log.debug(error, kycId);
                    response.setStatus(false);
                    response.setMessage("Failed to store video.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                String getCurrentStep = CommonSql.subscriberActivity(txnId, "org-auth-signatory-pin-generation", ipAddress, "UPDATE");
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
            response.setErrorCode("ERR-027");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> generatePinForAuthSig(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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
            String getCurrentStep = CommonSql.subscriberActivity(txnId, "org-consent-check", ipAddress, "UPDATE");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-050");
            response.setMessage("Contact Admin Support");
            log.error("generatePin", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getConsentPdfForOrg(String txn, HttpServletRequest httpServletRequest) {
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

    public static ResponseEntity<?> submitConsentPageForOrg(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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
            String getCurrentStep = CommonSql.subscriberActivity(txnId, "success", ipAddress, "UPDATE");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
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