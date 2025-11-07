package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.core.logs.Logger;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.model.api.WebResponse;
import com.kyc.model.kyc.InternalJson;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.SubscriberSql;
import com.kyc.validators.InputValidator;
import com.kyc.validators.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

public class UserCredentialsImpl {

    public static ResponseEntity<?> loadUserDataForPin(String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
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
            String usernameFromDb = (String) fetchSubscriberDetails.getOrDefault("username", "");

            Map<String, Object> map = new HashMap<>();
            map.put("applicantName", nameFromDb);
            map.put("applicantMobile", CommonUtils.maskMobile(mobileNoFromDb));
            map.put("applicantEmail", CommonUtils.maskEmail(emailFromDb));
            map.put("applicantNIC", tinFromDb);
            map.put("applicantDob", internalJson.getKycDetails().getIndividualApplicantDetails().getDateOfBirth());
            map.put("applicantUsername", usernameFromDb);

            response.setStatus(true);
            response.getDetails().setAdditionalDetails(map);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-046");
            response.setMessage("Contact Admin Support");
            log.error("loadUserData", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> updateUserPin(String jsonRequest, String txn, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            // Parse the JSON request to extract username and pin
            Map<String, Object> requestData = gson.fromJson(jsonRequest, Map.class);
            String requestUsername = (String) requestData.get("username");
            String pin = (String) requestData.get("pin");

            // Validate Username
            ValidationResult usernameValidation = InputValidator.validateUsername(requestUsername);
            if (!usernameValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(usernameValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            requestUsername = InputValidator.sanitizeUsername(requestUsername);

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
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            String username = (String) fetchBaseData.getOrDefault("username", "");

            // Encrypt the PIN before saving
            String encryptedPin = CodecUtils.sha256(pin);

            // Update the PIN in the database
            boolean updateSuccess = SubscriberSql.updateUserPin(username, encryptedPin, subscriberId);
            if (updateSuccess) {
                response.setStatus(true);
                response.getDetails().getRedirectionDetails().setNextPage("pin-reset-success");
            } else {
                response.setStatus(false);
                response.setMessage("Failed to update PIN.");
            }
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-047");
            response.setMessage("Contact Admin Support");
            log.error("updateUserPin", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

}
