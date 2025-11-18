package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.core.logs.Logger;
import com.kyc.model.kyc.InternalJson;
import com.kyc.model.api.WebResponse;
import com.kyc.service.integration.LiveLinessService;
import com.kyc.service.sql.CommonSql;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.core.utils.FileHandler;
import com.kyc.core.enums.Status;
import com.kyc.core.logs.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelfieCaptureServiceImpl {

    public static ResponseEntity<?> captureSelfie(String txn, String imgBase64, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
        int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
        if (fetchBaseDataStatus == 0) {
            response.setStatus(false);
            response.setMessage("Invalid session.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
        int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
        int workflowId = (int) fetchBaseData.getOrDefault("workflowId", 0);
        int blockId = (int) fetchBaseData.getOrDefault("blockId", 0);

        String kycGetJson = CommonSql.getKycJson(kycId);
        InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
        if (imgBase64 == null || imgBase64.isEmpty()) {
            response.setStatus(false);
            response.setMessage("Image data is missing. Please upload an image and try again.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        try {
            imgBase64 = CommonUtils.extractBase64Content(imgBase64);
            Map<String, Object> storeImg = FileHandler.saveFileConfig(httpServletRequest, "images", imgBase64, "image/png");
            Object statusObj = storeImg.get("status");
            if (Status.Success.equals(statusObj)) {
                String fileUrl = String.valueOf(storeImg.get("message"));
                String fileType = String.valueOf(storeImg.get("type"));
                FileHandler.addFileDetailToJson(internalJson, fileType, "selfie_capture", "Selfie", fileUrl, "", "", "", "", "", "");
            } else {
                String error = String.valueOf(storeImg.get("error"));
                log.debug(error, kycId);
                response.setStatus(false);
                response.setMessage("Failed to store Photo.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            try {
                Map<String, Object> configInfo = CommonSql.fetchWorkFlowConfigData(workflowId);
                int isLiveness = (int) configInfo.getOrDefault("is_liveness", 0);
                if (isLiveness == 0) {
                    CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                    String getCurrentStep = CommonSql.subscriberActivity(txnId, "selfie-capture", ipAddress, "UPDATE");
                    response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                InternalJson.VerificationDetails.CommonVerifyDetails commonVerifyDetails = new InternalJson.VerificationDetails.CommonVerifyDetails();
                List<InternalJson.VerificationDetails.CommonVerifyDetails> commonVerifyDetailsList = new ArrayList<>();
                commonVerifyDetailsList.add(commonVerifyDetails);
                internalJson.getVerificationDetails().setLiveness(commonVerifyDetailsList);
                response.setStatus(true);
                response.setMessage("Image saved successfully.");
                response.getDetails().setAdditionalDetails(additionalDetails);

                CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                String getCurrentStep = CommonSql.subscriberActivity(txnId, "selfie-capture", ipAddress, "UPDATE");
                response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
            } catch (Exception e) {
                log.error("Liveliness check failed: ", kycId, e);
                response.setStatus(false);
                response.setMessage("An error occurred during liveness verification. Please try again.");
                response.setErrorCode("ERR-033");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (Exception e) {
            log.error("Error during image decoding or saving for threadId: ", kycId, e);
            response.setStatus(false);
            response.setErrorCode("ERR-034");
            response.setMessage("Invalid base64 image data.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> livenessSelfieCapture(String txn, String imgBase64, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
        int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
        if (fetchBaseDataStatus == 0) {
            response.setStatus(false);
            response.setMessage("Invalid session.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
        int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
        int workflowId = (int) fetchBaseData.getOrDefault("workflowId", 0);
        int blockId = (int) fetchBaseData.getOrDefault("blockId", 0);

        String kycGetJson = CommonSql.getKycJson(kycId);
        InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
        if (imgBase64 == null || imgBase64.isEmpty()) {
            response.setStatus(false);
            response.setMessage("Image data is missing. Please upload an image and try again.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        try {
            imgBase64 = CommonUtils.extractBase64Content(imgBase64);
            Map<String, Object> storeImg = FileHandler.saveFileConfig(httpServletRequest, "images", imgBase64, "image/png");
            Object statusObj = storeImg.get("status");
            if (Status.Success.equals(statusObj)) {
                String fileUrl = String.valueOf(storeImg.get("message"));
                String fileType = String.valueOf(storeImg.get("type"));
                FileHandler.addFileDetailToJson(internalJson, fileType, "liveness_selfie_capture", "Liveness Selfie Capture", fileUrl, "", "", "", "", "", "");
            } else {
                String error = String.valueOf(storeImg.get("error"));
                log.debug(error, kycId);
                response.setStatus(false);
                response.setMessage("Failed to store Photo.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            try {
                Map<String, Object> configInfo = CommonSql.fetchWorkFlowConfigData(workflowId);
                int isLiveness = (int) configInfo.getOrDefault("is_liveness", 0);
                if (isLiveness == 0) {
                    CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                    String getCurrentStep = CommonSql.subscriberActivity(txnId, "liveness-selfie-capture", ipAddress, "UPDATE");
                    response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                Map<String, Object> liveLinessCheckForImageResponse = LiveLinessService.livenessCheckForImage(imgBase64);
                boolean checkStatusForLiveLiness = (boolean) liveLinessCheckForImageResponse.get("isSuccess");
                String category = (String) liveLinessCheckForImageResponse.get("category");
                if (checkStatusForLiveLiness || category != null) {
                    InternalJson.VerificationDetails.CommonVerifyDetails commonVerifyDetails = new InternalJson.VerificationDetails.CommonVerifyDetails();
                    commonVerifyDetails.setStatus(1);
                    commonVerifyDetails.setType("Liveness");
                    commonVerifyDetails.setProvider("AWS-Verifier");
                    commonVerifyDetails.setScore((Double) liveLinessCheckForImageResponse.get("spoofPredictionScore"));
                    commonVerifyDetails.setValidatedTime(DateTimeUtils.getCurrentDateTime());

                    List<InternalJson.VerificationDetails.CommonVerifyDetails> commonVerifyDetailsList = new ArrayList<>();
                    commonVerifyDetailsList.add(commonVerifyDetails);
                    internalJson.getVerificationDetails().setLiveness(commonVerifyDetailsList);
                    response.setStatus(true);
                    response.setMessage("Image saved successfully.");
                    additionalDetails.put("resp", liveLinessCheckForImageResponse);
                    additionalDetails.put("details", liveLinessCheckForImageResponse);
                    response.getDetails().setAdditionalDetails(additionalDetails);

                    CommonSql.setKycJson(kycId, gson.toJson(internalJson));
                    String getCurrentStep = CommonSql.subscriberActivity(txnId, "liveness-selfie-capture", ipAddress, "UPDATE");
                    response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
                } else {
                    response.setStatus(true);
                    response.setMessage(String.valueOf(liveLinessCheckForImageResponse.get("errMsg")));
                }
            } catch (Exception e) {
                log.error("Liveliness check failed: ", kycId, e);
                response.setStatus(false);
                response.setErrorCode("ERR-035");
                response.setMessage("An error occurred during liveness verification. Please try again.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (Exception e) {
            log.error("Error during image decoding or saving for threadId: ", kycId, e);
            response.setStatus(false);
            response.setErrorCode("ERR-049");
            response.setMessage("Invalid base64 image data.");
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

}