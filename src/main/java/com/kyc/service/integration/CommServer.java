package com.kyc.service.integration;

import com.google.gson.Gson;
import com.kyc.model.telcomm.CommEmailDetails;
import com.kyc.model.telcomm.CommResponse;
import com.kyc.model.telcomm.CommSmsDetails;
import com.kyc.core.utils.ApiClient;
import com.kyc.core.utils.CodecUtils;
import org.json.simple.JSONObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class CommServer {

    public static String sendSms(CommSmsDetails details) {
        String smsRequest;
        try {
            smsRequest = generateRequest("sms", details);
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            String smsResponse = ApiClient.performApiCall(details.getCommServerSendSmsURL(), smsRequest, httpHeaders, HttpMethod.POST, String.class);
            assert smsResponse != null;
            CommResponse response = new Gson().fromJson(smsResponse, CommResponse.class);
            if ("1".equals(response.getStatus())) {
                return "Success";
            } else {
                return response.getErrorMessage();
            }
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public static String sendEmail(CommEmailDetails details) {
        String emailRequest;
        try {
            emailRequest = generateRequest("email", details);
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            String emailResponse = ApiClient.performApiCall(details.getCommServerSendEmailURL(), emailRequest, httpHeaders, HttpMethod.POST, String.class);
            assert emailResponse != null;
            CommResponse response = new Gson().fromJson(emailResponse, CommResponse.class);
            if ("1".equals(response.getStatus())) {
                return "Success";
            } else {
                return response.getErrorMessage();
            }
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    private static String generateRequest(String mode, Object details) {
        JSONObject request = new JSONObject();
        if ("sms".equals(mode)) {
            CommSmsDetails smsDetails = (CommSmsDetails) details;
            request.put("AppCode", smsDetails.getCommServerSmsAppCode());
            request.put("AuthKey", smsDetails.getCommServerSmsAuthKey());
            request.put("requestVer", smsDetails.getCommServerSmsRequestVer());
            request.put("requestTs", java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy'-'MM'-'dd'T'HH':'mm':'ss")));
            request.put("requestTxn", CodecUtils.generateNumericTxnID(10));
            request.put("applicationID", smsDetails.getCommServerSmsApplicationID());
            if (smsDetails.isForeignNumber()) {
                request.put("SMSAccountID", smsDetails.getCommServerSmsAccountIDForeign());
            } else {
                request.put("SMSAccountID", smsDetails.getCommServerSmsAccountID());
            }
            request.put("MobileNo", smsDetails.getMobileNumber());
            request.put("Message", smsDetails.getMessage());
            request.put("templateID", smsDetails.getTemplateID());
        } else if ("email".equals(mode)) {
            CommEmailDetails emailDetails = (CommEmailDetails) details;
            request.put("AppCode", emailDetails.getCommServerEmailAppCode());
            request.put("AuthKey", emailDetails.getCommServerEmailAuthKey());
            request.put("requestVer", emailDetails.getCommServerEmailRequestVer());
            request.put("requestTs", java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy'-'MM'-'dd'T'HH':'mm':'ss")));
            request.put("requestTxn", CodecUtils.generateNumericTxnID(10));
            request.put("applicationID", emailDetails.getCommServerEmailApplicationID());
            String emailBody = org.bouncycastle.util.encoders.Base64.toBase64String(emailDetails.getEmailBody().getBytes());
            request.put("emailBody", emailBody);
            request.put("toEmailID", emailDetails.getToEmailId());
            request.put("mailSubject", emailDetails.getEmailSubject());
            request.put("ccAddress", emailDetails.getCcAddress());
            request.put("bccAddress", emailDetails.getBccAddress());
            request.put("fromName", emailDetails.getFromName());
            request.put("fromEmailID", emailDetails.getFromEmailId());
            request.put("replyTo", emailDetails.getReplyTo());
        }

        return request.toString();
    }

}