package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.controller.api.GenerateToken;
import com.kyc.controller.api.TransactionInit;
import com.kyc.core.config.AppProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.model.api.*;
import com.kyc.model.kyc.InternalJson;
import com.kyc.service.sql.CommonSql;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

public class CommonImpl {

    public static ResponseEntity<?> loadUserData(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
            String mobileNoFromDb = (String) fetchSubscriberDetails.getOrDefault("mobile", "");
            String emailFromDb = (String) fetchSubscriberDetails.getOrDefault("email", "");
            String nameFromDb = (String) fetchSubscriberDetails.getOrDefault("name", "");
            String tinFromDb = (String) fetchSubscriberDetails.getOrDefault("tin", "");

            Map<String, Object> map = new HashMap<>();
            map.put("applicantName", nameFromDb);
            map.put("applicantMobile", mobileNoFromDb);
//            map.put("applicantEmail", CommonUtils.maskEmail(emailFromDb));
            map.put("applicantEmail", emailFromDb);
            map.put("applicantNIC", tinFromDb);
            map.put("applicantDob", internalJson.getKycDetails().getIndividualApplicantDetails().getDateOfBirth());

            String videoOtp = CommonUtils.videoGenerateOtp();
            map.put("videoOtp", videoOtp);
            map.put("encVideoCode", CodecUtils.AesEncrypt(videoOtp, AppProperties.masProps().getAES_KEY()));

            response.setStatus(true);
            response.getDetails().setAdditionalDetails(map);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-001");
            response.setMessage("Contact Admin Support");
            log.error("loadUserData", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static void kycStatusUpdateForMarkedDiscrepancy(InternalJson internalJson, int kycId, String ipAddress, int userType, int userRole, String mobileNumber, int orgId) throws Exception {
        int documentStatus = internalJson.getVerificationDetails().getDocument().getStatus();
        int videoStatus = internalJson.getVerificationDetails().getVideo().getStatus();
        if (documentStatus == 1 && videoStatus == 1) {
            if (userType == 1) {        // Ind Applicant
                CommonSql.updateKycStatus(kycId, 7, ipAddress);
            } else if (userType == 2 && userRole == 1) {  // Org Auth Signatory
                CommonSql.updateKycStatus(kycId, 15, ipAddress);
            } else if (userType == 2 && userRole == 3) {  // Org Additional Auth Signatory
                CommonSql.updateKycStatus(kycId, 3, ipAddress);
            } else if (userType == 2 && userRole == 2) {  // Org Applicant
                boolean orgApplicantIsAuthSig = CommonSql.validateApplicantIsAuthSig(mobileNumber, orgId);
                if (orgApplicantIsAuthSig) {          // If org applicant is also an auth signatory
                    CommonSql.updateKycStatus(kycId, 7, ipAddress);
                } else {                            // If org applicant is not an auth signatory
                    CommonSql.updateKycStatus(kycId, 3, ipAddress);
                }
            }
        }
    }

    public static Map<String, Object> generateTxnrefViaApi(HttpServletRequest httpServletRequest, String workflowId, String username, String mobileNumber) {
        Map<String, Object> response = new HashMap<>();
        Gson gson = new Gson();
        String ts = DateTimeUtils.getIstTimeStamp();
        String txnForApi = CodecUtils.uuid();
        GenerateTokenReq generateTokenReq = new GenerateTokenReq();
        generateTokenReq.getMeta().setVer("1.0");
        generateTokenReq.getMeta().setTs(ts);
        generateTokenReq.getMeta().setTxn(txnForApi);
        generateTokenReq.getMeta().setHash(CodecUtils.sha256(txnForApi + ts + "569772275181"));
        generateTokenReq.getRequest().setClientCode("260449");

        String generateTokenStr = gson.toJson(generateTokenReq);
        ResponseEntity<?> generateTokenResp = GenerateToken.createToken(generateTokenStr);
        String generateTokenRespStr = (String) generateTokenResp.getBody();

        GenerateTokenResp generateTokenRespObj = gson.fromJson(generateTokenRespStr, GenerateTokenResp.class);

        InitiateTxnReq initiateTxnReq = new InitiateTxnReq();
        initiateTxnReq.getMeta().setVer("1.0");
        initiateTxnReq.getMeta().setTs(ts);
        initiateTxnReq.getMeta().setTxn(txnForApi);
        initiateTxnReq.getMeta().setHash(CodecUtils.sha256(txnForApi + ts + "569772275181"));
        initiateTxnReq.getRequest().getAuthentication().setClientCode("260449");
        initiateTxnReq.getRequest().getAuthentication().setToken(generateTokenRespObj.getResponse().getToken());
        initiateTxnReq.getRequest().getWorkflowDetails().setWorkflowid(workflowId);
        initiateTxnReq.getRequest().getBrandingDetails().setLeftLogoTemplateID("905618f434a84cb69f766a7ef0a65a53");
        initiateTxnReq.getRequest().getBrandingDetails().setRightLogoTemplateID("e4a1efd2760249b79b08d014cbcb8d9c");
        initiateTxnReq.getRequest().getUrls().setRedirectionURL("https://www.lankapay.net/en");
        initiateTxnReq.getRequest().getUrls().setCallBackURL("");
        initiateTxnReq.getRequest().getPersonalDetails().getUsername().setValue(username);
        initiateTxnReq.getRequest().getPersonalDetails().getMobileNumber().setValue(mobileNumber);

        String initiateTxnStr = gson.toJson(initiateTxnReq);
        ResponseEntity<?> initiateTxnResp = TransactionInit.initiateTxn(initiateTxnStr, httpServletRequest);
        String initiateTxnRespStr = (String) initiateTxnResp.getBody();

        InitTxnResponse initTxnResponse = gson.fromJson(initiateTxnRespStr, InitTxnResponse.class);
        if (initTxnResponse.isStatus()) {
            response.put("status", true);
            response.put("txnref", "/index?txnref=" + initTxnResponse.getTxnref());
        } else {
            response.put("status", true);
            response.put("message", initTxnResponse.getErrorMessage());
        }
        return response;
    }

    public static ResponseEntity<?> checkEmail(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0, txnId;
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
            txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            boolean emailValidationRequired = (boolean) fetchTxnConfig.getOrDefault("email_validation_required", "");

            Map<String, Object> map = new HashMap<>();
            // emailVerifyStatus = true means email is verified (cannot edit)
            // emailVerifyStatus = false means email is NOT verified (can edit)
            if (emailValidationRequired && internalJson.getVerificationDetails().getEmail().getStatus() == 0) {
                map.put("emailVerifyStatus", false);  // Email NOT verified - can edit
            } else {
                map.put("emailVerifyStatus", true);   // Email IS verified - cannot edit
            }
            response.setStatus(true);
            response.getDetails().setAdditionalDetails(map);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-001");
            response.setMessage("Contact Admin Support");
            log.error("loadUserData", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> updateEmail(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0, txnId;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String emailId = (String) data.getOrDefault("emailId", "");

            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            boolean emailValidationRequired = (boolean) fetchTxnConfig.getOrDefault("email_validation_required", "");

            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
            String emailFromDb = (String) fetchSubscriberDetails.getOrDefault("email", "");
            if (emailValidationRequired && internalJson.getVerificationDetails().getEmail().getStatus() == 0) {
                OtpTriggerServiceImpl.sendEmailLink(txnId, kycId, subscriberId, emailId, httpServletRequest, log);
                response.setStatus(true);
                response.setMessage("Verify your email address.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            } else {
                response.setStatus(false);
                response.setMessage("Email is already verified, cannot be updated.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-001");
            response.setMessage("Contact Admin Support");
            log.error("loadUserData", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> refreshSession(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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

            // Refresh the session by accessing it
            if (httpServletRequest.getSession(false) != null) {
                httpServletRequest.getSession(false).setMaxInactiveInterval(600); // 10 minutes in seconds
                log.debug("Session refreshed successfully for kycId: " + kycId + " from IP: " + ipAddress, kycId);
                response.setStatus(true);
                response.setMessage("Session refreshed successfully.");
            } else {
                response.setStatus(false);
                response.setMessage("Session expired.");
            }
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-001");
            response.setMessage("Failed to refresh session.");
            log.error("refreshSession", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> logout(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                // Session already invalid, consider it a successful logout
                response.setStatus(true);
                response.setMessage("Session ended.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            // Invalidate the session
            if (httpServletRequest.getSession(false) != null) {
                httpServletRequest.getSession(false).invalidate();
                log.debug("Session invalidated successfully for kycId: " + kycId + " from IP: " + ipAddress, kycId);
            }

            response.setStatus(true);
            response.setMessage("Logged out successfully.");
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-001");
            response.setMessage("Failed to logout.");
            log.error("logout", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> fetchTxnDetails(String transactionNumber, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(transactionNumber);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            String finalJsonStr = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(finalJsonStr, InternalJson.class);
            response.getDetails().setAdditionalDetails(Map.of("finalJson", internalJson));
            response.setStatus(true);
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("API-1020");
            response.setMessage("Unknown error : Please contact administrator.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

}