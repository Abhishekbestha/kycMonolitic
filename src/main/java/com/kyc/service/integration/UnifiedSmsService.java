package com.kyc.service.integration;

import com.google.gson.Gson;
import com.kyc.core.config.AppProperties;
import com.kyc.core.utils.ApiClient;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.model.telcomm.CommSmsDetails;
import com.kyc.model.telcomm.SmsDetails;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

public class UnifiedSmsService {

    /**
     * Sends SMS using either CommServer or Rich Communication service based on COMM_SERVER_ENABLE flag
     *
     * @param mobileNumber Mobile number with ISD code
     * @param isdCode ISD code (e.g., "91", "+91", "00")
     * @param message SMS message content
     * @param templateID Template ID for the SMS
     * @return "Success" if SMS sent successfully, error message otherwise
     */
    public static String sendSms(String mobileNumber, String isdCode, String message, String templateID) {
        boolean commServerEnable = CommonUtils.safeParseBoolean(AppProperties.masProps().getCOMM_SERVER_ENABLE());
        if (commServerEnable) {
            return sendViaCommServer(mobileNumber, isdCode, message, templateID);
        } else {
            return sendViaRichCommunication(mobileNumber, message);
        }
    }

    /**
     * Send SMS via CommServer
     */
    private static String sendViaCommServer(String mobileNumber, String isdCode, String message, String templateID) {
        CommSmsDetails commSmsDetails = new CommSmsDetails();
        commSmsDetails.setCommServerSendSmsURL(AppProperties.masProps().getCOMMSERVER_SENDSMS_URL());

        // Determine if foreign number
        boolean isForeign = !(isdCode.isEmpty() || isdCode.equals("91") || isdCode.equals("+91"));
        commSmsDetails.setForeignNumber(isForeign);

        if (isForeign) {
            commSmsDetails.setCommServerSmsAccountIDForeign(AppProperties.masProps().getCOMMSERVER_SMS_ACCOUNT_ID_FOREIGN());
        } else {
            commSmsDetails.setCommServerSmsAccountID(AppProperties.masProps().getCOMMSERVER_SMS_ACCOUNT_ID());
        }

        commSmsDetails.setCommServerSmsAppCode(AppProperties.masProps().getCOMMSERVER_SMS_APPCODE());
        commSmsDetails.setCommServerSmsApplicationID(AppProperties.masProps().getCOMMSERVER_SMS_APPLICATION_ID());
        commSmsDetails.setCommServerSmsAuthKey(AppProperties.masProps().getCOMMSERVER_SMS_AUTHKEY());
        commSmsDetails.setCommServerSmsRequestVer(AppProperties.masProps().getCOMMSERVER_SMS_REQUESTVER());
        commSmsDetails.setMobileNumber(isdCode + mobileNumber);
        commSmsDetails.setPurpose("KYC authentication");
        commSmsDetails.setMessage(message);
        commSmsDetails.setTemplateID(templateID);

        return CommServer.sendSms(commSmsDetails);
    }

    /**
     * Send SMS via Rich Communication service
     */
    private static String sendViaRichCommunication(String mobileNumber, String message) {
        SmsDetails.Message msg = new SmsDetails.Message();
        msg.setClientRef(AppProperties.masProps().getRICH_COMMUNICATION_SMS_CLIENT_REF());
        msg.setNumber(mobileNumber);
        msg.setMask(AppProperties.masProps().getRICH_COMMUNICATION_SMS_CLIENT_MASK());
        msg.setText(message);
        msg.setCampaignName(AppProperties.masProps().getRICH_COMMUNICATION_SMS_CAMPAIGN_NAME());

        SmsDetails smsDetailsReq = new SmsDetails();
        smsDetailsReq.setMessages(List.of(msg));

        return triggerSms(smsDetailsReq);
    }

    private static String triggerSms(SmsDetails details) {
        String smsRequest;
        Gson gson = new Gson();
        try {
            smsRequest = gson.toJson(details);
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            httpHeaders.set("USER", "lankaclear5");
            httpHeaders.set("DIGEST", "bc687f8180cb218572444bfe72cf85ef");
            httpHeaders.set("CREATED", DateTimeUtils.getIstTimeStamp());
            String smsResponse = ApiClient.performApiCall(AppProperties.masProps().getRICH_COMMUNICATION_SMS_URL(), smsRequest, httpHeaders, HttpMethod.POST, String.class);
            assert smsResponse != null;

            // Parse response as Map to handle Rich Communication API response format
            Map<String, Object> response = gson.fromJson(smsResponse, Map.class);

            // Check overall resultCode (0 = SUCCESS)
            Object resultCodeObj = response.get("resultCode");
            int resultCode = resultCodeObj instanceof Double ? ((Double) resultCodeObj).intValue() :
                    (resultCodeObj instanceof Integer ? (Integer) resultCodeObj : -1);

            if (resultCode == 0) {
                // Check individual message result
                List<Map<String, Object>> messages = (List<Map<String, Object>>) response.get("messages");

                if (messages != null && !messages.isEmpty()) {
                    Map<String, Object> messageResult = messages.get(0);
                    Object msgResultCodeObj = messageResult.get("resultCode");
                    int msgResultCode = msgResultCodeObj instanceof Double ? ((Double) msgResultCodeObj).intValue() :
                            (msgResultCodeObj instanceof Integer ? (Integer) msgResultCodeObj : -1);
                    String resultDesc = (String) messageResult.getOrDefault("resultDesc", "");
                    if (msgResultCode == 0 || resultDesc.equalsIgnoreCase("SUCCESS")) {
                        return "Success";
                    } else {
                        return (String) messageResult.getOrDefault("resultDesc", "Failed to send SMS");
                    }
                }
                return "Success";
            } else {
                return (String) response.getOrDefault("resultDesc", "Unknown error");
            }
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
