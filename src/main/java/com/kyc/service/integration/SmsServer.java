package com.kyc.service.integration;

import com.google.gson.Gson;
import com.kyc.core.config.AppProperties;
import com.kyc.core.utils.ApiClient;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.model.telcomm.CommResponse;
import com.kyc.model.telcomm.SmsDetails;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class SmsServer {

    public static String sendSms(SmsDetails details) {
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

}
