package com.kyc.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.kyc.core.config.AppProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.core.utils.*;
import com.kyc.model.api.WebResponse;
import com.kyc.model.kyc.ExternalJson;
import com.kyc.model.kyc.InternalJson;
import com.kyc.model.telcomm.EmailDetails;
import com.kyc.service.integration.SmtpServer;
import com.kyc.service.sql.CommonSql;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuccessServiceImpl {

    public static ResponseEntity<?> handleSuccessInit(@RequestParam("txn") String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) throws Exception {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
        int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
        if (fetchBaseDataStatus == 0) {
            response.setStatus(false);
            response.setMessage("Invalid session.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
        int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
        int workflowId = (int) fetchBaseData.getOrDefault("workflowId", 0);
        int orgId = (int) fetchBaseData.getOrDefault("orgId", 0);
        int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
        Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
        String kycGetJson = CommonSql.getKycJson(kycId);
        InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

        // Update document status based on file details
        if (internalJson.getFileDetails().isEmpty()) {
            internalJson.getVerificationDetails().getDocument().setStatus(0);
        } else {
            boolean allFilesActive = internalJson.getFileDetails().stream()
                    .allMatch(fileObject -> "1".equals(fileObject.getIsActiveStatus()));
            internalJson.getVerificationDetails().getDocument().setStatus(allFilesActive ? 1 : 0);
            internalJson.getVerificationDetails().getDocument().setIpAddress(ipAddress);
            internalJson.getVerificationDetails().getDocument().setValidatedTime(DateTimeUtils.getIstTimeStamp());
        }

        // Update the KYC JSON with the modified document status
        CommonSql.setKycJson(kycId, gson.toJson(internalJson));

        String dataToRedirect = "";
        Map<String, Object> dataPost = new HashMap<>();
        ExternalJson externalJson = ResponseJsonBuilder.mapInternalToExternal(internalJson);
        Gson gsonFinal = new GsonBuilder().setPrettyPrinting().create();
        JsonElement apiJSON = gsonFinal.toJsonTree(externalJson);
        dataPost.put("Status", 1);
        dataPost.put("ErrorMessage", "");
        dataPost.put("TransactionNumber", txn);
        dataPost.put("Details", apiJSON);
        dataToRedirect = gson.toJson(dataPost);
        // UPDATE KYC STATUS BASED ON WORKFLOW
        Map<String, Object> fetchWorkflowDetails = CommonSql.getWorkflowDetailsById(workflowId);
        String workflowCode = (String) fetchWorkflowDetails.getOrDefault("code", "");
        if (workflowCode.equalsIgnoreCase("h38ah1o1")) {
            CommonSql.updateKycStatus(kycId, 7, ipAddress); // Update to "Pending for CA Approval" status
//            SubscriberSql.updateSubscriberKycStatusHistory(kycId, 7, "Pending for CA Approval", ipAddress);
        } else if (workflowCode.equalsIgnoreCase("d90re4s1")) {
            CommonSql.updateKycStatus(kycId, 15, ipAddress); // Update to "Pending for Legal L1 Approval" status
//            SubscriberSql.updateSubscriberKycStatusHistory(kycId, 15, "Pending for Legal L1 Approval", ipAddress);
        } else if (workflowCode.equalsIgnoreCase("688fcb77")) {
            CommonSql.updateKycStatus(kycId, 3, ipAddress); // Update to "Pending For Authorised Signatory Approval" status
//            SubscriberSql.updateSubscriberKycStatusHistory(kycId, 3, "Pending For Authorised Signatory Approval", ipAddress);
        } else if (workflowCode.equalsIgnoreCase("2fdfga1c")) {
            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
            String mobileNoFromDb = (String) fetchSubscriberDetails.getOrDefault("mobile", "");
            boolean checkApplicant = CommonSql.validateApplicantIsAuthSig(mobileNoFromDb, orgId);
            if (checkApplicant) {
                CommonSql.updateKycStatus(kycId, 3, ipAddress); // Update to "Pending For Authorised Signatory Approval" status
//                SubscriberSql.updateSubscriberKycStatusHistory(kycId, 3, "Pending For Authorised Signatory Approval", ipAddress);
            } else {
                CommonSql.updateKycStatus(kycId, 7, ipAddress); // Update to "Pending for CA Approval" status
//                SubscriberSql.updateSubscriberKycStatusHistory(kycId, 7, "Pending for CA Approval", ipAddress);
            }
        }
        String CallBackURL = fetchTxnConfig.get("callback_url") == null ? "" : (String) fetchTxnConfig.get("callback_url");
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            ApiClient.performApiCall(CallBackURL, dataToRedirect, httpHeaders, HttpMethod.POST, Void.class);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-036");
            response.setMessage("Contact Admin Support");
        }
        String redirectionUrl = fetchTxnConfig.get("redirect_url") == null ? "" : (String) fetchTxnConfig.get("redirect_url");
        response.setStatus(true);
        response.setMessage(redirectionUrl);

        // Fetch KYC transaction number from database using kycId
        String kycTransactionNumber = CommonSql.getTransactionNumberByKycId(kycId);
        Map<String, Object> shareKycTxn = Map.of("rawTxn", kycTransactionNumber);
        ObjectMapper mapper = new ObjectMapper();
        String shareJson = mapper.writeValueAsString(shareKycTxn);

        additionalDetails.put("txnToShare", CodecUtils.AesEncrypt(txn, AppProperties.masProps().getAES_KEY()));
        additionalDetails.put("kycTxnToShare", CodecUtils.AesEncrypt(shareJson, AppProperties.masProps().getAES_KEY()));
        response.getDetails().setAdditionalDetails(additionalDetails);

        Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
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

        /* MANAGE EMAIL CONTENT */
        StringBuilder mailBody = new StringBuilder();
        mailBody.append(CommonUtils.loadHtmlTemplate("/mailcontent/KycCompletedNotify.html"));
        String mailBodyStr = mailBody.toString();
        mailBodyStr = mailBodyStr.replace("[User]", nameFromDb);
        mailBodyStr = mailBodyStr.replace("[Link]", txnref);
        mailBodyStr = mailBodyStr.replace("[Sender]", "LankaPay Team");
        mailBody = new StringBuilder(mailBodyStr);

        /* SEND EMAIL OTP */
        EmailDetails emailDetails = new EmailDetails();
        emailDetails.setMailBody(mailBody.toString());
        emailDetails.setMailSubject("KYC Process Completed");
        emailDetails.setToAddress(List.of(emailFromDb));
        SmtpServer.sendEmail(emailDetails);
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

}
