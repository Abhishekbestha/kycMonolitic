package com.kyc.service.integration;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.kyc.model.liveness.LivelinessResponse;
import com.kyc.service.sql.MassProperties;
import com.kyc.utils.ApiClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class LiveLinessService {

    public static LivelinessResponse livenessCheckForVideo(String id, String awsRefId) {
        LivelinessResponse livelinessResponse = new LivelinessResponse();
        try {
            MassProperties massProperties = MassProperties.getConfigurations();
            String url = massProperties.getVIDEO_LIVENESS_URL();
            String token = massProperties.getVIDEO_LIVENESS_TOKEN();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
//            headers.set("SignatureHeader", "XYZ");
            if (token != null && !token.isEmpty()) {
                headers.set("Authorization", token);
            }

            Map<String, String> dataObj = new HashMap<>();
            dataObj.put("objectKey", id);
            if (awsRefId != null && !awsRefId.isEmpty()) {
                dataObj.put("referenceImageKey", awsRefId);
            }

            String result = ApiClient.performApiCall(url, dataObj, headers, HttpMethod.POST, String.class);
            if (result != null && !result.isEmpty()) {
                try {
                    livelinessResponse = new Gson().fromJson(result, LivelinessResponse.class);
                } catch (JsonSyntaxException e) {
                    livelinessResponse = new LivelinessResponse();
                    livelinessResponse.setError("Invalid JSON response");
                }
            } else {
                livelinessResponse = new LivelinessResponse();
                livelinessResponse.setError("Empty or unexpected response");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            livelinessResponse.setError("Exception occurred: " + ex.getMessage());
        }
        return livelinessResponse;
    }

    public static Map<String, Object> livenessCheckForImage(String imgBase64) {
        Map<String, Object> response = new HashMap<>();
        try {
            MassProperties massProperties = MassProperties.getConfigurations();
            String url = massProperties.getIMAGE_LIVENESS_URL();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpYXQiOjE3MjQyMDkwOTIsImV4cCI6MTcyNzIwOTA5Mn0.XMe9le1V6MHPBFjx53FwtTJCe4bjuolXUk3_JHZm2Bc");

            Map<String, String> dataObj = new HashMap<>();
            dataObj.put("imageb64", imgBase64);

            String result = ApiClient.performApiCall(url, dataObj, headers, HttpMethod.POST, String.class);
            if (result != null && !result.isEmpty()) {
                Gson gson = new Gson();
                Type type = new TypeToken<Map<String, Object>>() {
                }.getType();
                Map<String, Object> parsedJson = gson.fromJson(result, type);

                boolean isSuccess = (Boolean) parsedJson.get("isSuccess");
                if (isSuccess) {
                    Map<String, Object> prediction = (Map<String, Object>) parsedJson.get("prediction");
                    String category = (String) prediction.get("category");
                    if ("bonafide".equalsIgnoreCase(category)) {
                        Map<String, Object> verbose = (Map<String, Object>) prediction.get("verbose");
                        double spoofPredictionScore = ((Number) verbose.get("spoofPredictionScore")).doubleValue();
                        String faceB64 = (String) verbose.get("faceB64");
                        String transactionID = (String) parsedJson.get("transactionID");

                        response.put("isSuccess", true);
                        response.put("transactionID", transactionID);
                        response.put("faceB64", faceB64);
                        response.put("spoofPredictionScore", spoofPredictionScore);
                        response.put("category", category);
                    } else {
                        response.put("isSuccess", false);
                        response.put("errMsg", "Category is not bonafide");
                    }
                } else {
                    response.put("isSuccess", false);
                    response.put("errMsg", "Liveness check failed");
                }
            } else {
                response.put("isSuccess", false);
                response.put("errMsg", "Empty or invalid response");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            response.put("isSuccess", false);
            response.put("errMsg", ex.getMessage());
        }
        return response;
    }

}