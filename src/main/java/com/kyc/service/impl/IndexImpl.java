package com.kyc.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kyc.core.config.AppProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.model.api.WebResponse;
import com.kyc.model.kyc.InternalJson;
import com.kyc.model.telcomm.EmailDetails;
import com.kyc.service.integration.SmtpServer;
import com.kyc.service.sql.*;
import com.kyc.validators.InputValidator;
import com.kyc.validators.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.bouncycastle.util.encoders.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IndexImpl {

    public static ResponseEntity<?> proceedVerificationInfo(String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalResp = new HashMap<>();

        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String mobileNumber = (String) data.getOrDefault("mobileNumber", "");
            String emailId = (String) data.getOrDefault("emailId", "");
            String mobileOtp = (String) data.getOrDefault("mobileOtp", "");
            String txn = (String) data.getOrDefault("txn", "");
            String transactionNumber = CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY());
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(transactionNumber);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int workflowId = (int) fetchBaseData.getOrDefault("workflowId", 0);
            String transactionNo = (String) fetchBaseData.getOrDefault("transactionNo", "");
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            String orgName = (String) fetchTxnConfig.getOrDefault("org_name", "");
            String redirectionUrl = fetchTxnConfig.get("redirect_url") == null ? "" : (String) fetchTxnConfig.get("redirect_url");
            String username = fetchTxnConfig.get("user_name") == null ? "" : (String) fetchTxnConfig.get("user_name");
            String isdCode = (String) fetchTxnConfig.getOrDefault("isd_number", "+94");
            boolean mobileValidationRequired = (boolean) fetchTxnConfig.getOrDefault("mobile_validation_required", "");
            boolean emailValidationRequired = (boolean) fetchTxnConfig.getOrDefault("email_validation_required", "");

            Map<String, Object> fetchWorkflowDetails = CommonSql.getWorkflowDetailsById(workflowId);
            String workflowCode = (String) fetchWorkflowDetails.getOrDefault("code", "");

            if (mobileValidationRequired) {
                // Validate Mobile Number
                ValidationResult mobileValidation = InputValidator.validateMobileNumber(mobileNumber);
                if (!mobileValidation.isValid()) {
                    response.setStatus(false);
                    response.setMessage(mobileValidation.getMessage());
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Sanitize mobile number
                mobileNumber = InputValidator.sanitizeMobileNumber(mobileNumber);

                // Validate Email (if provided)
                if (emailValidationRequired && emailId != null && !emailId.trim().isEmpty()) {
                    ValidationResult emailValidation = InputValidator.validateEmail(emailId);
                    if (!emailValidation.isValid()) {
                        response.setStatus(false);
                        response.setMessage(emailValidation.getMessage());
                        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                    }
                    // Sanitize email
                    emailId = InputValidator.sanitizeEmail(emailId);
                }

                // Validate OTP
                ValidationResult otpValidation = InputValidator.validateOTP(mobileOtp);
                if (!otpValidation.isValid()) {
                    response.setStatus(false);
                    response.setMessage(otpValidation.getMessage());
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Sanitize OTP
                mobileOtp = InputValidator.sanitizeOTP(mobileOtp);

                // Check OTP block status (5 wrong attempts in last 10 min)
                String blockMessage = OtpServicesSql.isBlockedFailedAttempts(txnId, "", "mobile");
                if (blockMessage != null) {
                    response.setStatus(false);
                    response.setMessage(blockMessage);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Fetch OTP details
                Map<String, Object> otpDetails = OtpServicesSql.fetchOtpDetails(txnId, "mobile", mobileOtp);

                if (otpDetails == null) {
                    // No OTP found → invalid
                    OtpServicesSql.insertOtpAttempt(txnId, "", "mobile", mobileOtp, 0, ipAddress);
                    response.setStatus(false);
                    response.setMessage("Invalid mobile OTP.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                String otpValueDb = (String) otpDetails.get("otp_value");
                String contactValue = (String) otpDetails.get("contact_value");
                String otpExpireTimeDb = (String) otpDetails.get("expires_at");
                String verificationType = (String) otpDetails.get("verification_type");
                boolean isUsed = (int) otpDetails.get("is_used") == 1;

                if (!mobileNumber.equalsIgnoreCase(contactValue)) {
                    response.setStatus(false);
                    response.setMessage("Invalid Mobile Number.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Expiry check
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss a");
                Date otpExpiry = dateFormat.parse(otpExpireTimeDb);
                if (otpExpiry.before(new Date())) {
                    OtpServicesSql.insertOtpAttempt(txnId, contactValue, verificationType, mobileOtp, 0, ipAddress);
                    response.setStatus(false);
                    response.setMessage("OTP expired, please request a new one.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Match check
                if (!otpValueDb.trim().equals(mobileOtp.trim()) || isUsed) {
                    OtpServicesSql.insertOtpAttempt(txnId, contactValue, verificationType, mobileOtp, 0, ipAddress);
                    response.setStatus(false);
                    response.setMessage("Mobile OTP is invalid.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Success → mark OTP as used
                OtpServicesSql.updateOtpIsUsed(txnId, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss a").format(new Date()), true);
                OtpServicesSql.insertOtpAttempt(txnId, contactValue, verificationType, mobileOtp, 1, ipAddress);
            }
            Map<String, Object> jsonForHeader = new HashMap<>();
            jsonForHeader.put("ts", DateTimeUtils.getIstTimeStamp());
            jsonForHeader.put("workflow", workflowId);
            jsonForHeader.put("mobileNumber", mobileNumber);

            InternalJson internalJson = new InternalJson();

            String kycId = "";
            String subscriberId = "";
            ResponseEntity<?> earlyReturn = null;
            boolean triggerInitiateMail = false;

            switch (workflowCode.toLowerCase()) {

                case "h38ah1o1" -> {  // Individual Flow
                    Map<String, String> result = handleIndividualFlow(txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "d90re4s1" -> { // Organization AuthSig Flow
                    Map<String, String> result = handleOrgAuthSigFlow(orgName, txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "688fcb77" -> { // Existing Org AuthSig Flow
                    Map<String, String> result = handleExistingOrgAuthSigFlow(orgName, txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "2fdfga1c" -> { // Existing Org Applicant Flow
                    Map<String, String> result = handleExistingOrgApplicantFlow(orgName, txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "d5c158f4" -> { // Individual Renewal Flow
                    Map<String, String> result = handleIndividualRenewalFlow(txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "0e58b2fb" -> { // Org Auth Renewal Flow
                    Map<String, String> result = handleOrgAuthRenewalFlow(orgName, txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "a3f23415" -> { // Org Applicant Renewal Flow
                    Map<String, String> result = handleOrgApplicantRenewalFlow(orgName, txn, txnId, emailId, mobileNumber, isdCode, ipAddress, gson, httpServletRequest,
                            response, additionalResp, internalJson, jsonForHeader, redirectionUrl);
                    kycId = result.get("kycId");
                    subscriberId = result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                    triggerInitiateMail = true;
                }

                case "a92ce30c" -> { // Track or Explicit Flow
                    return handleTrackAndExplicitFlow(mobileNumber, txn, gson, httpServletRequest,
                            response, additionalResp, jsonForHeader, internalJson);
                }

                case "51aa13d8" -> { // Pin generation or Reset Pin Flow
                    Map<String, Object> result = handlePinGenerationFlow(mobileNumber, username, txn, gson, httpServletRequest,
                            response, additionalResp, jsonForHeader, internalJson);
                    kycId = (String) result.get("kycId");
                    subscriberId = (String) result.get("subscriberId");
                    if (result.containsKey("earlyReturn")) {
                        earlyReturn = ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(result.get("earlyReturn"));
                    }
                }

                default -> {
                    response.setStatus(false);
                    response.setMessage("Invalid workflow code or unsupported flow.");
                }
            }
            internalJson.getVerificationDetails().getMobile().setStatus(1);
            internalJson.getVerificationDetails().getMobile().setValidatedTime(DateTimeUtils.getIstTimeStamp());
            response.getDetails().setAdditionalDetails(additionalResp);
            if (earlyReturn != null) {
                return earlyReturn;
            }

            if (emailValidationRequired && internalJson.getVerificationDetails().getEmail().getStatus() != 1) {
                OtpTriggerServiceImpl.sendEmailLink(txnId, CommonUtils.safeParseInt(kycId), CommonUtils.safeParseInt(subscriberId), emailId, httpServletRequest, log);
            }

            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(CommonUtils.safeParseInt(subscriberId));
            String emailFromDb = (String) fetchSubscriberDetails.getOrDefault("email", "");
            String nameFromDb = (String) fetchSubscriberDetails.getOrDefault("name", "");
            Map<String, Object> callApi = CommonImpl.generateTxnrefViaApi(httpServletRequest, "a92ce30c", "", "");
            boolean apiStatus = (boolean) callApi.getOrDefault("status", false);
            if (!apiStatus) {
                String apiMessage = (String) callApi.getOrDefault("message", "");
                response.setStatus(false);
                response.setMessage(apiMessage);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String txnref = AppProperties.masProps().getBASE_URL_KYC() + callApi.getOrDefault("txnref", "");

            if (triggerInitiateMail) {
                StringBuilder mailBody = new StringBuilder();
                mailBody.append(CommonUtils.loadHtmlTemplate("/mailcontent/KycInitiateNotify.html"));
                String mailBodyStr = mailBody.toString();
                mailBodyStr = mailBodyStr.replace("[User]", nameFromDb.isBlank() ? "user" : nameFromDb);
                mailBodyStr = mailBodyStr.replace("[Link]", txnref);
                mailBodyStr = mailBodyStr.replace("[Sender]", "LankaPay Team");
                mailBody = new StringBuilder(mailBodyStr);

                /* SEND EMAIL OTP */
                EmailDetails emailDetails = new EmailDetails();
                emailDetails.setMailBody(mailBody.toString());
                emailDetails.setMailSubject("KYC Initiated");
                emailDetails.setToAddress(List.of(emailFromDb));
                SmtpServer.sendEmail(emailDetails);
            }

            // Update transaction status to 1 (completed) when everything is successful
            if (response.isStatus()) {
                TransactionsSql.updateTxnStatus(txnId, 1);
            }

            CommonSql.setKycJson(CommonUtils.safeParseInt(kycId), gson.toJson(internalJson));
        } catch (ParseException e) {
            log.error("Error while parsing date.", "", e);
            response.setStatus(false);
            response.setMessage("Invalid date format in OTP expiry.");
        } catch (Exception e) {
            log.error("VerifyContactInfo/ProcessVerificationInfo", "", e);
            response.setStatus(false);
            response.setMessage("An unexpected error occurred. Please try again.");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    private static Map<String, String> handleIndividualFlow(String txn, int txnId, String emailId, String mobileNumber, String isdCode, String ipAddress,
                                                            Gson gson, HttpServletRequest httpServletRequest,
                                                            WebResponse response, Map<String, Object> additionalResp,
                                                            InternalJson internalJson, Map<String, Object> map, String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId = "", subscriberId = "";
        Map<String, Object> individualCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, "0", "1", null);
        kycId = (String) individualCheck.getOrDefault("kyc_id", 0);
        subscriberId = (String) individualCheck.getOrDefault("subscriber_id", 0);
        String kycStatus = (String) individualCheck.getOrDefault("kyc_status", "0");
        String txnIdForCurrentStep = (String) individualCheck.getOrDefault("txn_id", "0");
        String eligibleToEnroll = (String) individualCheck.getOrDefault("continue_enrollment", "0");
        String subscriberTxn = (String) individualCheck.getOrDefault("transaction_number", "0");
        if (kycStatus.equalsIgnoreCase("2") && eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for drop-off users
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(txnIdForCurrentStep), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("rawTxn", subscriberTxn);
        } else if (eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for users with different KYC status
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            String kycStatusValue = (String) individualCheck.getOrDefault("statusname", "");
            String kycEnrolmentState = (String) individualCheck.getOrDefault("enrollment_state", "");
            response.setStatus(false);
            if (kycStatus.equalsIgnoreCase("4") || kycStatus.equalsIgnoreCase("8") || kycStatus.equalsIgnoreCase("12") || kycStatus.equalsIgnoreCase("16")) {
                additionalResp.put("infoEnable", true);
            }
            response.setMessage(kycStatusValue);
            additionalResp.put("enrolmentState", kycEnrolmentState);
            response.getDetails().setAdditionalDetails(additionalResp);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("showKycStatusInfoModal", true);
            response.getDetails().getRedirectionDetails().setNextPage(redirectionUrl);
            result.put("earlyReturn", gson.toJson(response));
        } else {
            long saveAndGetKycId = SubscriberSql.saveSubscriber(txnId, 2, gson.toJson(internalJson), "", emailId, mobileNumber, isdCode, "", "", 1, 0, 0);
            if (saveAndGetKycId == 0) {
                response.setStatus(false);
                response.setMessage("Unable to save subscriber.");
            }
            kycId = String.valueOf(CommonUtils.safeParseLongToInt(saveAndGetKycId));
            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(CommonUtils.safeParseInt(kycId));
            subscriberId = (String) getSubscriberDetails.getOrDefault("subscriber_id", "0");
            CommonSql.subscriberActivity(txnId, "ind-applicant-information", ipAddress, "UPDATE");
            response.setStatus(true);
            additionalResp.put("isExistsOrg", false);
            additionalResp.put("userType", "Individual");
            response.getDetails().getRedirectionDetails().setNextPage("ind-applicant-information");
            CommonSql.setKycJson(CommonUtils.safeParseLongToInt(saveAndGetKycId), gson.toJson(internalJson));
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        }
        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    private static Map<String, String> handleOrgAuthSigFlow(String orgName, String txn, int txnId, String emailId, String mobileNumber, String isdCode,
                                                            String ipAddress, Gson gson, HttpServletRequest httpServletRequest,
                                                            WebResponse response, Map<String, Object> additionalResp,
                                                            InternalJson internalJson, Map<String, Object> map,
                                                            String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId, subscriberId;
        Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
        int orgId = (int) fetchOrgDetails.getOrDefault("orgId", 0);
        if (orgId != 0) {
            response.setStatus(true);
            additionalResp.put("orgMsg", "Organization is already enrolled.");
            response.getDetails().setAdditionalDetails(additionalResp);
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }
        Map<String, Object> orgSubCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, String.valueOf(orgId), "2", "1");
        kycId = (String) orgSubCheck.getOrDefault("kyc_id", 0);
        subscriberId = (String) orgSubCheck.getOrDefault("subscriber_id", 0);
        String kycStatus = (String) orgSubCheck.getOrDefault("kyc_status", "0");
        String txnIdForCurrentStep = (String) orgSubCheck.getOrDefault("txn_id", "0");
        String eligibleToEnroll = (String) orgSubCheck.getOrDefault("continue_enrollment", "0");
        String subscriberTxn = (String) orgSubCheck.getOrDefault("transaction_number", "0");
        if (kycStatus.equalsIgnoreCase("2") && eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for drop-off users
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(txnIdForCurrentStep), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        } else if (eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for users with different KYC status
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            String kycStatusValue = (String) orgSubCheck.getOrDefault("statusname", "");
            String kycEnrolmentState = (String) orgSubCheck.getOrDefault("enrollment_state", "");
            response.setStatus(false);
            if (kycStatus.equalsIgnoreCase("4") || kycStatus.equalsIgnoreCase("8") || kycStatus.equalsIgnoreCase("12") || kycStatus.equalsIgnoreCase("16")) {
                additionalResp.put("infoEnable", true);
            }
            response.setMessage(kycStatusValue);
            additionalResp.put("enrolmentState", kycEnrolmentState);
            response.getDetails().setAdditionalDetails(additionalResp);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("showKycStatusInfoModal", true);
            response.getDetails().getRedirectionDetails().setNextPage(redirectionUrl);
            result.put("earlyReturn", gson.toJson(response));
        } else {
            long saveAndGetKycId = SubscriberSql.saveSubscriber(txnId, 2, gson.toJson(internalJson), "", emailId, mobileNumber, isdCode, "", "", 2, 0, 0);
            if (saveAndGetKycId == 0) {
                response.setStatus(false);
                response.setMessage("Unable to save subscriber.");
            }
            kycId = String.valueOf(CommonUtils.safeParseLongToInt(saveAndGetKycId));
            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(CommonUtils.safeParseInt(kycId));
            subscriberId = (String) getSubscriberDetails.getOrDefault("subscriber_id", "0");
            CommonSql.subscriberActivity(txnId, "org-enroll", ipAddress, "UPDATE");
            response.setStatus(true);
            additionalResp.put("isExistsOrg", false);
            additionalResp.put("userType", "Organization");
            response.getDetails().getRedirectionDetails().setNextPage("org-enroll");
            CommonSql.setKycJson(CommonUtils.safeParseLongToInt(saveAndGetKycId), gson.toJson(internalJson));
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        }
        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    private static Map<String, String> handleExistingOrgAuthSigFlow(String orgName, String txn, int txnId, String emailId, String mobileNumber, String isdCode,
                                                                    String ipAddress, Gson gson, HttpServletRequest httpServletRequest,
                                                                    WebResponse response, Map<String, Object> additionalResp,
                                                                    InternalJson internalJson, Map<String, Object> map, String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId = "", subscriberId = "";
        Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
        int orgStatus = (int) fetchOrgDetails.getOrDefault("organizationStatus", 0);
        String orgStatusMsg = (String) fetchOrgDetails.getOrDefault("orgStatusMsg", "");
        if (orgStatus == 1 || orgStatus == 3) { // Organization Pending or organization Rejected
            response.setStatus(true);
            additionalResp.put("orgMsg", orgStatusMsg);
            response.getDetails().setAdditionalDetails(additionalResp);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }
        int orgId = (int) fetchOrgDetails.getOrDefault("orgId", 0);
        if (orgId == 0) {
            response.setStatus(true);
            additionalResp.put("orgMsg", "Invalid Organization.");
            response.getDetails().setAdditionalDetails(additionalResp);
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }
        Map<String, Object> orgSubCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, String.valueOf(orgId), "2", "1,3");
        subscriberId = (String) orgSubCheck.getOrDefault("subscriber_id", 0);
        kycId = (String) orgSubCheck.getOrDefault("kyc_id", 0);
        String kycStatus = (String) orgSubCheck.getOrDefault("kyc_status", "0");
        String txnIdForCurrentStep = (String) orgSubCheck.getOrDefault("txn_id", "0");
        String eligibleToEnroll = (String) orgSubCheck.getOrDefault("continue_enrollment", "0");
        String subscriberTxn = (String) orgSubCheck.getOrDefault("transaction_number", "0");
        if (kycStatus.equalsIgnoreCase("2") && eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for drop-off users
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(txnIdForCurrentStep), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        } else if (eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for users with different KYC status
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            String kycStatusValue = (String) orgSubCheck.getOrDefault("statusname", "");
            String kycEnrolmentState = (String) orgSubCheck.getOrDefault("enrollment_state", "");
            response.setStatus(false);
            if (kycStatus.equalsIgnoreCase("4") || kycStatus.equalsIgnoreCase("8") || kycStatus.equalsIgnoreCase("12") || kycStatus.equalsIgnoreCase("16")) {
                additionalResp.put("infoEnable", true);
            }
            response.setMessage(kycStatusValue);
            additionalResp.put("enrolmentState", kycEnrolmentState);
            response.getDetails().setAdditionalDetails(additionalResp);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("showKycStatusInfoModal", true);
            response.getDetails().getRedirectionDetails().setNextPage(redirectionUrl);
            result.put("earlyReturn", gson.toJson(response));
        } else {
            long saveAndGetKycId = SubscriberSql.saveSubscriber(txnId, 2, gson.toJson(internalJson), "", emailId, mobileNumber, isdCode, "", "", 2, 3, orgId);
            if (saveAndGetKycId == 0) {
                response.setStatus(false);
                response.setMessage("Unable to save subscriber.");
            }
            kycId = String.valueOf(CommonUtils.safeParseLongToInt(saveAndGetKycId));
            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(CommonUtils.safeParseInt(kycId));
            subscriberId = (String) getSubscriberDetails.getOrDefault("subscriber_id", "0");
            CommonSql.subscriberActivity(txnId, "existing-org-auth-signatory-enroll", ipAddress, "UPDATE");
            response.setStatus(true);
            additionalResp.put("isExistsOrg", true);
            additionalResp.put("userType", "Organization");
            additionalResp.put("orgId", orgId);
            additionalResp.put("organizationName", orgName);
            additionalResp.put("role", "OrgAuthSignatory");
            response.getDetails().getRedirectionDetails().setNextPage("existing-org-auth-signatory-enroll");
            CommonSql.setKycJson(CommonUtils.safeParseLongToInt(saveAndGetKycId), gson.toJson(internalJson));
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        }
        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    private static Map<String, String> handleExistingOrgApplicantFlow(String orgName, String txn, int txnId, String emailId, String mobileNumber, String isdCode,
                                                                      String ipAddress, Gson gson, HttpServletRequest httpServletRequest,
                                                                      WebResponse response, Map<String, Object> additionalResp,
                                                                      InternalJson internalJson, Map<String, Object> map, String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId = "", subscriberId = "";
        Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
        int orgStatus = (int) fetchOrgDetails.getOrDefault("organizationStatus", 0);
        String orgStatusMsg = (String) fetchOrgDetails.getOrDefault("orgStatusMsg", "");
        if (orgStatus == 1 || orgStatus == 3) { // Organization Pending or organization Rejected
            response.setStatus(true);
            additionalResp.put("orgMsg", orgStatusMsg);
            response.getDetails().setAdditionalDetails(additionalResp);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }
        int orgId = (int) fetchOrgDetails.getOrDefault("orgId", 0);
        if (orgId == 0) {
            response.setStatus(true);
            additionalResp.put("orgMsg", "Invalid Organization.");
            response.getDetails().setAdditionalDetails(additionalResp);
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }
        Map<String, Object> orgSubCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, String.valueOf(orgId), "2", "2");
        subscriberId = (String) orgSubCheck.getOrDefault("subscriber_id", 0);
        kycId = (String) orgSubCheck.getOrDefault("kyc_id", 0);
        String kycStatus = (String) orgSubCheck.getOrDefault("kyc_status", "0");
        String txnIdForCurrentStep = (String) orgSubCheck.getOrDefault("txn_id", "0");
        String eligibleToEnroll = (String) orgSubCheck.getOrDefault("continue_enrollment", "0");
        String subscriberTxn = (String) orgSubCheck.getOrDefault("transaction_number", "0");
        if (kycStatus.equalsIgnoreCase("2") && eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for drop-off users
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(txnIdForCurrentStep), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        } else if (eligibleToEnroll.equalsIgnoreCase("0")) {
            // Load existing JSON for users with different KYC status
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(kycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            String kycStatusValue = (String) orgSubCheck.getOrDefault("statusname", "");
            String kycEnrolmentState = (String) orgSubCheck.getOrDefault("enrollment_state", "");
            response.setStatus(false);
            if (kycStatus.equalsIgnoreCase("4") || kycStatus.equalsIgnoreCase("8") || kycStatus.equalsIgnoreCase("12") || kycStatus.equalsIgnoreCase("16")) {
                additionalResp.put("infoEnable", true);
            }
            response.setMessage(kycStatusValue);
            additionalResp.put("enrolmentState", kycEnrolmentState);
            response.getDetails().setAdditionalDetails(additionalResp);
            // No need to save JSON here as we're just loading existing data
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", subscriberTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("showKycStatusInfoModal", true);
            response.getDetails().getRedirectionDetails().setNextPage(redirectionUrl);
            result.put("earlyReturn", gson.toJson(response));
        } else {
            long saveAndGetKycId = SubscriberSql.saveSubscriber(txnId, 2, gson.toJson(internalJson), "", emailId, mobileNumber, isdCode, "", "", 2, 2, orgId);
            if (saveAndGetKycId == 0) {
                response.setStatus(false);
                response.setMessage("Unable to save subscriber.");
            }
            kycId = String.valueOf(CommonUtils.safeParseLongToInt(saveAndGetKycId));
            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(CommonUtils.safeParseInt(kycId));
            subscriberId = (String) getSubscriberDetails.getOrDefault("subscriber_id", "0");
            CommonSql.subscriberActivity(txnId, "existing-org-applicant-info", ipAddress, "UPDATE");
            response.setStatus(true);
            additionalResp.put("isExistsOrg", true);
            additionalResp.put("userType", "Organization");
            additionalResp.put("orgId", orgId);
            additionalResp.put("organizationName", orgName);
            additionalResp.put("role", "OrgApplicant");
            response.getDetails().getRedirectionDetails().setNextPage("existing-org-applicant-info");
            CommonSql.setKycJson(CommonUtils.safeParseLongToInt(saveAndGetKycId), gson.toJson(internalJson));
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
        }
        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    private static ResponseEntity<?> handleTrackAndExplicitFlow(String mobileNumber, String txn,
                                                                Gson gson, HttpServletRequest httpServletRequest,
                                                                WebResponse response, Map<String, Object> additionalResp, Map<String, Object> map,
                                                                InternalJson internalJson) throws Exception {
        String kycId = "";
        Map<String, Object> subscriberCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, "0", "", null);
        String kycStatus = (String) subscriberCheck.getOrDefault("kyc_status", "0");
        String decryptedTxn = CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY());
        if (!kycStatus.equalsIgnoreCase("1")) {
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage("track-application");
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
        }
        response.getDetails().setAdditionalDetails(additionalResp);
        CommonSql.setKycJson(CommonUtils.safeParseInt(kycId), gson.toJson(internalJson));
        map.put("rawTxn", decryptedTxn);
        map.put("mobileNumber", mobileNumber); // Add mobileNumber to token for track application
        additionalResp.put("txnToSendRedirect", txn);
        String verificationValue = gson.toJson(map);
        String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
        assert encValue != null;
        additionalResp.put("txn", encValue);
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }


    private static Map<String, Object> handlePinGenerationFlow(String mobileNumber, String username, String txn,
                                                               Gson gson, HttpServletRequest httpServletRequest,
                                                               WebResponse response, Map<String, Object> additionalResp, Map<String, Object> map,
                                                               InternalJson internalJson) throws Exception {
        String kycId = "", subscriberId = "";
        Map<String, Object> result = new HashMap<>();
        if (username == null || username.isBlank()) {
            response.setStatus(false);
            response.setMessage("username cannot be empty.");
            response.getDetails().setAdditionalDetails(additionalResp);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }
        Map<String, String> subscriberCheck = SubscriberSql.getUserKycDetailsForPinGen(username);
        String mobileFromDB = subscriberCheck.getOrDefault("mobile", "0");
        String kycStatus = subscriberCheck.getOrDefault("kycStatus", "0");
        String kycStatusMsg = subscriberCheck.getOrDefault("statusName", "0");
        String subscriberTxn = subscriberCheck.getOrDefault("transactionNumber", "0");
        String subscriberStatus = subscriberCheck.getOrDefault("status", "0");
        subscriberId = subscriberCheck.getOrDefault("subscriberId", "0");
        kycId = subscriberCheck.getOrDefault("kycId", "0");

        if (subscriberStatus.equalsIgnoreCase("kycStatus")) {
            response.setStatus(false);
            response.setMessage(kycStatusMsg);
            response.getDetails().setAdditionalDetails(additionalResp);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        if (!mobileNumber.isBlank() && !mobileNumber.equalsIgnoreCase(mobileFromDB)) {
            response.setStatus(false);
            response.setMessage("Invalid combination of mobile number and username.");
            response.getDetails().setAdditionalDetails(additionalResp);
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        if (!kycStatus.equalsIgnoreCase("1")) {
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage("reset-pin");
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
        }
        response.getDetails().setAdditionalDetails(additionalResp);
        CommonSql.setKycJson(CommonUtils.safeParseInt(kycId), gson.toJson(internalJson));
        map.put("rawTxn", subscriberTxn);
        additionalResp.put("txnToSendRedirect", txn);
        String verificationValue = gson.toJson(map);
        String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
        assert encValue != null;
        additionalResp.put("txn", encValue);
        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    public static ResponseEntity<?> loadIndexPage(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        try {
            JsonObject obj = JsonParser.parseString(txn).getAsJsonObject();
            String tokenToConsider = obj.get("txnref").getAsString();
            if (tokenToConsider == null || tokenToConsider.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Invalid token.");
                response.getDetails().getRedirectionDetails().setNextPage("ErrorPages/Error400");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String base64DecodeToken = new String(Base64.decode(tokenToConsider));
            String decryptTxnref = CodecUtils.AesDecrypt(base64DecodeToken, AppProperties.masProps().getAES_KEY());
            assert decryptTxnref != null;
            String[] parts = decryptTxnref.split("\\|");
            if (parts.length == 2) {
                String transactionNumber = parts[0];
                boolean txnCheck = ApiSql.validateTxn(transactionNumber);
                if (txnCheck) {
                    Map<String, Object> fetchSubscriber = CommonSql.fetchSubscriber(transactionNumber);
                    int txnId = (int) fetchSubscriber.get("txnId");

                    Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
                    int workflowId = (int) fetchTxnConfig.getOrDefault("workflow_id", 0);
                    String mobileNumber = (String) fetchTxnConfig.getOrDefault("mobile_number", "");
                    String emailId = (String) fetchTxnConfig.getOrDefault("email_id", "");
                    String isdNumber = (String) fetchTxnConfig.getOrDefault("isd_number", "+94");
                    String orgName = (String) fetchTxnConfig.getOrDefault("org_name", "");
                    String userName = (String) fetchTxnConfig.getOrDefault("user_name", "");
                    boolean mobileValidationRequired = (boolean) fetchTxnConfig.getOrDefault("mobile_validation_required", "");

                    String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
                    CommonSql.subscriberActivity(txnId, "index", ipAddress, "INSERT");

                    response.setStatus(true);
                    Map<String, Object> additionalDetails = new HashMap<>();
                    additionalDetails.put("txn", CodecUtils.AesEncrypt(transactionNumber, AppProperties.masProps().getAES_KEY()));
                    additionalDetails.put("mobileNumber", mobileNumber);
                    additionalDetails.put("emailId", emailId);
                    additionalDetails.put("isdCode", isdNumber);

                    // Fetch logo template IDs for index page
                    String leftLogo = java.util.Objects.equals(fetchTxnConfig.get("left_logo_template_id"), "")
                        ? "e4a1efd2760249b79b08d014cbcb8d9c"
                        : (String) fetchTxnConfig.get("left_logo_template_id");
                    String rightLogo = java.util.Objects.equals(fetchTxnConfig.get("right_logo_template_id"), "")
                        ? "e4a1efd2760249b79b08d014cbcb8d9c"
                        : (String) fetchTxnConfig.get("right_logo_template_id");
                    additionalDetails.put("leftLogoTemplateID", leftLogo);
                    additionalDetails.put("rightLogoTemplateID", rightLogo);

                    Map<String, Object> fetchWorkflowDetails = CommonSql.getWorkflowDetailsById(workflowId);
                    String workflowCode = (String) fetchWorkflowDetails.getOrDefault("code", "");
                    if (workflowCode.equalsIgnoreCase("688fcb77") || workflowCode.equalsIgnoreCase("2fdfga1c")) {
                        additionalDetails.put("orgNameEnable", true);
                        additionalDetails.put("orgName", orgName);
                    }
                    additionalDetails.put("commonInst", true);
                    if (!mobileValidationRequired && !workflowCode.equalsIgnoreCase("51aa13d8")) {
                        Map<String, Object> byPassOtpReqForProceed = new HashMap<>();
                        byPassOtpReqForProceed.put("mobileNumber", mobileNumber);
                        byPassOtpReqForProceed.put("emailId", emailId);
                        byPassOtpReqForProceed.put("orgName", orgName);
                        byPassOtpReqForProceed.put("txn", CodecUtils.AesEncrypt(transactionNumber, AppProperties.masProps().getAES_KEY()));
                        return proceedVerificationInfo(gson.toJson(byPassOtpReqForProceed), httpServletRequest, log);
                    }
                    if (workflowCode.equalsIgnoreCase("a92ce30c")) {
                        additionalDetails.put("hideEmail", true);
                        additionalDetails.put("commonInst", false);
                        additionalDetails.put("trackApplicationInst", true);
                    }
                    if (workflowCode.equalsIgnoreCase("51aa13d8")) {
                        additionalDetails.put("hideEmail", true);
                        additionalDetails.put("commonInst", false);
                        additionalDetails.put("trackApplicationInst", true);
                        additionalDetails.put("userName", userName);
                    }
                    response.getDetails().setAdditionalDetails(additionalDetails);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                } else {
                    response.setStatus(false);
                    response.getDetails().getRedirectionDetails().setNextPage("ErrorPages/Error400");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            } else {
                response.setStatus(false);
                response.getDetails().getRedirectionDetails().setNextPage("ErrorPages/Error400");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (Exception e) {
            log.error("loadIndexPage", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-010");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    private static Map<String, String> handleIndividualRenewalFlow(String txn, int txnId, String emailId, String mobileNumber, String isdCode, String ipAddress,
                                                                   Gson gson, HttpServletRequest httpServletRequest,
                                                                   WebResponse response, Map<String, Object> additionalResp,
                                                                   InternalJson internalJson, Map<String, Object> map, String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId = "", subscriberId = "";

        // Step 1: Check for active old KYC (is_active_status = 1)
        Map<String, Object> activeKycCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, "0", "1", null);
        subscriberId = (String) activeKycCheck.getOrDefault("subscriber_id", "0");
        String activeKycId = (String) activeKycCheck.getOrDefault("kyc_id", "0");
        String kycExpiryDateStr = (String) activeKycCheck.getOrDefault("kyc_expiry_date", "");

        // Step 2: Check if subscriber exists
        if (subscriberId.equals("0")) {
            response.setStatus(false);
            response.setMessage("No existing subscriber found. Please enroll first.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        // Step 3: Check for inactive renewal KYC (is_active_status = 0, status = 2)
        Map<String, Object> inactiveRenewalCheck = SubscriberSql.getInactiveRenewalKyc(CommonUtils.safeParseLong(subscriberId));
        String inactiveKycId = (String) inactiveRenewalCheck.getOrDefault("kyc_id", "0");
        String inactiveTxnId = (String) inactiveRenewalCheck.getOrDefault("txn_id", "0");
        String inactiveTxn = (String) inactiveRenewalCheck.getOrDefault("transaction_number", "0");

        // Step 4: If inactive renewal exists (drop-off scenario), continue from there
        if (!inactiveKycId.equals("0")) {
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(inactiveKycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(inactiveTxnId), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", inactiveTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("rawTxn", inactiveTxn);
            result.put("kycId", inactiveKycId);
            result.put("subscriberId", subscriberId);
            return result;
        }

        // Step 5: Check active KYC status
        if (!activeKycId.equals("0")) {
            // Parse expiry date
            Date expiryDate = null;
            try {
                if (!kycExpiryDateStr.isEmpty()) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    expiryDate = sdf.parse(kycExpiryDateStr);
                }
            } catch (Exception e) {
                // Ignore parse error
            }

            // Check if KYC is expired
            boolean isExpired = expiryDate != null && expiryDate.before(new Date());

            if (!isExpired) {
                // Active non-expired KYC exists - cannot renew
                response.setStatus(false);
                response.setMessage("Active KYC exists. Renewal not allowed.");
                result.put("earlyReturn", gson.toJson(response));
                return result;
            }

            // KYC is expired - check grace period
            int gracePeriodDays = AppProperties.masProps().getGracePeriodDays();
            boolean withinGracePeriod = MasProperties.isWithinGracePeriod(expiryDate, gracePeriodDays);

            if (!withinGracePeriod) {
                // Expired and outside grace period
                response.setStatus(false);
                response.setMessage("KYC expired beyond grace period. Please contact administrator.");
                result.put("earlyReturn", gson.toJson(response));
                return result;
            }

            // Within grace period - allow renewal
        }

        // Step 6: Create new inactive renewal KYC (is_active_status = 0)
        long renewalKycId = SubscriberSql.renewSubscriberKyc(txnId, CommonUtils.safeParseLong(subscriberId), 2, gson.toJson(internalJson));
        if (renewalKycId == 0) {
            response.setStatus(false);
            response.setMessage("Unable to create renewal KYC.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        kycId = String.valueOf(renewalKycId);
        CommonSql.subscriberActivity(txnId, "ind-applicant-information", ipAddress, "UPDATE");
        response.setStatus(true);
        additionalResp.put("isExistsOrg", false);
        additionalResp.put("userType", "Individual");
        additionalResp.put("isRenewal", true);
        response.getDetails().getRedirectionDetails().setNextPage("ind-applicant-information");
        CommonSql.setKycJson(CommonUtils.safeParseLongToInt(renewalKycId), gson.toJson(internalJson));
        httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
        map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
        additionalResp.put("txnToSendRedirect", txn);
        String verificationValue = gson.toJson(map);
        String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
        assert encValue != null;
        additionalResp.put("txn", encValue);

        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    private static Map<String, String> handleOrgAuthRenewalFlow(String orgName, String txn, int txnId, String emailId, String mobileNumber, String isdCode,
                                                                String ipAddress, Gson gson, HttpServletRequest httpServletRequest,
                                                                WebResponse response, Map<String, Object> additionalResp,
                                                                InternalJson internalJson, Map<String, Object> map,
                                                                String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId, subscriberId;

        // Step 1: Get organization details
        Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
        int orgId = (int) fetchOrgDetails.getOrDefault("orgId", 0);

        if (orgId == 0) {
            response.setStatus(false);
            response.setMessage("Organization not found. Please enroll the organization first.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        // Step 2: Check for active old KYC (is_active_status = 1)
        Map<String, Object> activeKycCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, String.valueOf(orgId), "2", "1");
        subscriberId = (String) activeKycCheck.getOrDefault("subscriber_id", "0");
        String activeKycId = (String) activeKycCheck.getOrDefault("kyc_id", "0");
        String kycExpiryDateStr = (String) activeKycCheck.getOrDefault("kyc_expiry_date", "");

        // Step 3: Check if subscriber exists
        if (subscriberId.equals("0")) {
            response.setStatus(false);
            response.setMessage("No existing authorized signatory found. Please enroll first.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        // Step 4: Check for inactive renewal KYC (is_active_status = 0, status = 2)
        Map<String, Object> inactiveRenewalCheck = SubscriberSql.getInactiveRenewalKyc(CommonUtils.safeParseLong(subscriberId));
        String inactiveKycId = (String) inactiveRenewalCheck.getOrDefault("kyc_id", "0");
        String inactiveTxnId = (String) inactiveRenewalCheck.getOrDefault("txn_id", "0");
        String inactiveTxn = (String) inactiveRenewalCheck.getOrDefault("transaction_number", "0");

        // Step 5: If inactive renewal exists (drop-off scenario), continue from there
        if (!inactiveKycId.equals("0")) {
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(inactiveKycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(inactiveTxnId), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", inactiveTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("rawTxn", inactiveTxn);
            result.put("kycId", inactiveKycId);
            result.put("subscriberId", subscriberId);
            return result;
        }

        // Step 6: Check active KYC status
        if (!activeKycId.equals("0")) {
            // Parse expiry date
            java.util.Date expiryDate = null;
            try {
                if (!kycExpiryDateStr.isEmpty()) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    expiryDate = sdf.parse(kycExpiryDateStr);
                }
            } catch (Exception e) {
                // Ignore parse error
            }

            // Check if KYC is expired
            boolean isExpired = expiryDate != null && expiryDate.before(new java.util.Date());

            if (!isExpired) {
                // Active non-expired KYC exists - cannot renew
                response.setStatus(false);
                response.setMessage("Active KYC exists. Renewal not allowed.");
                result.put("earlyReturn", gson.toJson(response));
                return result;
            }

            // KYC is expired - check grace period
            int gracePeriodDays = AppProperties.masProps().getGracePeriodDays();
            boolean withinGracePeriod = MasProperties.isWithinGracePeriod(expiryDate, gracePeriodDays);

            if (!withinGracePeriod) {
                // Expired and outside grace period
                response.setStatus(false);
                response.setMessage("KYC expired beyond grace period. Please contact administrator.");
                result.put("earlyReturn", gson.toJson(response));
                return result;
            }

            // Within grace period - allow renewal
        }

        // Step 7: Create new inactive renewal KYC (is_active_status = 0)
        long renewalKycId = SubscriberSql.renewSubscriberKyc(txnId, CommonUtils.safeParseLong(subscriberId), 2, gson.toJson(internalJson));
        if (renewalKycId == 0) {
            response.setStatus(false);
            response.setMessage("Unable to create renewal KYC.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        kycId = String.valueOf(renewalKycId);
        CommonSql.subscriberActivity(txnId, "org-auth-signatory-enroll", ipAddress, "UPDATE");
        response.setStatus(true);
        additionalResp.put("isExistsOrg", true);
        additionalResp.put("userType", "Organization");
        additionalResp.put("isRenewal", true);
        response.getDetails().getRedirectionDetails().setNextPage("org-auth-signatory-enroll");
        CommonSql.setKycJson(CommonUtils.safeParseLongToInt(renewalKycId), gson.toJson(internalJson));
        httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
        map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
        additionalResp.put("txnToSendRedirect", txn);
        String verificationValue = gson.toJson(map);
        String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
        assert encValue != null;
        additionalResp.put("txn", encValue);

        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

    private static Map<String, String> handleOrgApplicantRenewalFlow(String orgName, String txn, int txnId, String emailId, String mobileNumber, String isdCode,
                                                                     String ipAddress, Gson gson, HttpServletRequest httpServletRequest,
                                                                     WebResponse response, Map<String, Object> additionalResp,
                                                                     InternalJson internalJson, Map<String, Object> map,
                                                                     String redirectionUrl) throws Exception {
        Map<String, String> result = new HashMap<>();
        String kycId, subscriberId;

        // Get organization details
        Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
        int orgId = (int) fetchOrgDetails.getOrDefault("orgId", 0);

        if (orgId == 0) {
            response.setStatus(false);
            response.setMessage("Organization not found. Please enroll the organization first.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        // Step 1: Check for active KYC (is_active_status = 1)
        // This query returns records where is_active_status = 1 only
        Map<String, Object> activeKycCheck = SubscriberSql.checkSubscriberEnrolmentState(mobileNumber, String.valueOf(orgId), "2", "2");
        subscriberId = (String) activeKycCheck.getOrDefault("subscriber_id", "0");
        String activeKycId = (String) activeKycCheck.getOrDefault("kyc_id", "0");
        String activeKycExpiryDate = (String) activeKycCheck.getOrDefault("kyc_expiry_date", "");

        // Step 2: Check if subscriber exists
        if (subscriberId.equals("0")) {
            // Subscriber doesn't exist - cannot renew
            response.setStatus(false);
            response.setMessage("No existing applicant found. Please enroll first.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        // Step 3: Check for inactive renewal KYC (is_active_status = 0, status = 2)
        // This handles drop-off scenario where user started renewal but didn't complete
        Map<String, Object> inactiveRenewalCheck = SubscriberSql.getInactiveRenewalKyc(CommonUtils.safeParseLong(subscriberId));
        String inactiveKycId = String.valueOf(inactiveRenewalCheck.getOrDefault("kyc_id", 0L));
        String inactiveTxnId = String.valueOf(inactiveRenewalCheck.getOrDefault("txn_id", 0));
        String inactiveTxn = (String) inactiveRenewalCheck.getOrDefault("transaction_number", "");

        // Step 4: If inactive renewal KYC exists (drop-off scenario), allow continuation
        if (!inactiveKycId.equals("0")) {
            // Load existing KYC JSON data
            String existingKycJson = CommonSql.getKycJson(CommonUtils.safeParseInt(inactiveKycId));
            if (existingKycJson != null && !existingKycJson.isEmpty()) {
                internalJson = gson.fromJson(existingKycJson, InternalJson.class);
            }

            // Fetch the last step where user dropped off
            response.setStatus(true);
            String getCurrentStep = CommonSql.subscriberActivity(CommonUtils.safeParseInt(inactiveTxnId), "", ipAddress, "FETCH");
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
            map.put("rawTxn", inactiveTxn);
            additionalResp.put("txnToSendRedirect", txn);
            String verificationValue = gson.toJson(map);
            String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
            assert encValue != null;
            additionalResp.put("txn", encValue);
            additionalResp.put("rawTxn", inactiveTxn);
            additionalResp.put("isRenewal", true);

            kycId = inactiveKycId;
            result.put("kycId", kycId);
            result.put("subscriberId", subscriberId);
            return result;
        }

        // Step 5: Check active KYC status and validate renewal eligibility
        if (!activeKycId.equals("0")) {
            // Parse expiry date
            java.util.Date expiryDate = null;
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                expiryDate = sdf.parse(activeKycExpiryDate);
            } catch (Exception e) {
                // Ignore parse error
            }

            // Check if KYC has expired
            boolean isExpired = expiryDate != null && expiryDate.before(new java.util.Date());

            if (!isExpired) {
                // KYC is still valid - renewal not allowed
                response.setStatus(false);
                response.setMessage("Active KYC is still valid. Renewal not allowed.");
                result.put("earlyReturn", gson.toJson(response));
                return result;
            }

            // KYC has expired - check if within grace period
            int gracePeriodDays = AppProperties.masProps().getGracePeriodDays();
            boolean withinGracePeriod = MasProperties.isWithinGracePeriod(expiryDate, gracePeriodDays);

            if (!withinGracePeriod) {
                // Outside grace period - renewal not allowed
                response.setStatus(false);
                response.setMessage("KYC has expired and is outside the renewal grace period. Please contact support.");
                result.put("earlyReturn", gson.toJson(response));
                return result;
            }

            // Within grace period - proceed with renewal
            // The old KYC will remain active (is_active_status = 1) until L2 approval
        }

        // Step 6: Create new inactive renewal KYC (is_active_status = 0, kyc_status = 2)
        // This KYC will be activated only when L2 approves (kyc_status = 8)
        long renewalKycId = SubscriberSql.renewSubscriberKyc(txnId, CommonUtils.safeParseLong(subscriberId), 2, gson.toJson(internalJson));
        if (renewalKycId == 0) {
            response.setStatus(false);
            response.setMessage("Unable to create renewal KYC.");
            result.put("earlyReturn", gson.toJson(response));
            return result;
        }

        // Setup response for redirection to first renewal page
        kycId = String.valueOf(renewalKycId);
        CommonSql.subscriberActivity(txnId, "existing-org-applicant-info", ipAddress, "UPDATE");
        response.setStatus(true);
        additionalResp.put("isExistsOrg", true);
        additionalResp.put("userType", "Organization");
        additionalResp.put("isRenewal", true);
        response.getDetails().getRedirectionDetails().setNextPage("existing-org-applicant-info");
        CommonSql.setKycJson(CommonUtils.safeParseLongToInt(renewalKycId), gson.toJson(internalJson));
        httpServletRequest.getSession().setAttribute("tokenToConsider", CodecUtils.uuid());
        map.put("rawTxn", CodecUtils.AesDecrypt(txn, AppProperties.masProps().getAES_KEY()));
        additionalResp.put("txnToSendRedirect", txn);
        String verificationValue = gson.toJson(map);
        String encValue = CodecUtils.AesEncrypt(verificationValue, AppProperties.masProps().getAES_KEY());
        assert encValue != null;
        additionalResp.put("txn", encValue);

        result.put("kycId", kycId);
        result.put("subscriberId", subscriberId);
        return result;
    }

}