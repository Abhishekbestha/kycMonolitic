package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.core.utils.TokenGenerator;
import com.kyc.model.api.FetchKycDetailsReq;
import com.kyc.model.api.FetchKycDetailsResp;
import com.kyc.model.api.UserAuthenticateResp;
import com.kyc.model.telcomm.SmsDetailsResponse;
import com.kyc.service.impl.ApiVerifyClient;
import com.kyc.service.integration.UnifiedSmsService;
import com.kyc.service.sql.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class UserAuthenticate {

    private static final Logger<Class<?>> log = new LoggerFactory<>(UserAuthenticate.class);

    public static ResponseEntity<?> subscriptionBasedPlan(FetchKycDetailsReq requestData, FetchKycDetailsResp response, int kycId) {
        Gson gson = new Gson();
        try {
            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(kycId);
            String mobileNo = (String) getSubscriberDetails.getOrDefault("mobile", "");
            boolean isActive = ApiSql.hasSubscriptionActivePlan(mobileNo);
            if (!isActive) {
                // No active subscription — fallback to transaction-based plan
                response.setDetails(Map.of("Subscription plan", "No active subscription plan found."));
                log.debug("No active subscription plan found. Checking transaction-based plan...", kycId);
                return transactionBasedPlan(requestData, response, kycId);
            }
            response.setTransactionNumber(requestData.getMeta().getTxn());
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorMessage("Unknown error.");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> transactionBasedPlan(FetchKycDetailsReq requestData, FetchKycDetailsResp response, int kycId) {
        Gson gson = new Gson();
        try {
            Map<String, Object> checkStock = ApiSql.checkStockAvailability(kycId);
            boolean stockStatus = (boolean) checkStock.getOrDefault("status", false);
            String stockMsg = (String) checkStock.getOrDefault("msg", "");
            if (!stockStatus) {
                log.debug("No subscription plan available.", kycId);
                response.setStatus(false);
                response.setErrorMessage(stockMsg);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            response.setTransactionNumber(requestData.getMeta().getTxn());
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorMessage("Unknown error.");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    @PostMapping("/api/userAuthenticate")
    public ResponseEntity<?> fetchKycDetails(@RequestBody String request, HttpServletRequest httpServletRequest) {
        Gson gson = new Gson();
        FetchKycDetailsReq requestData;
        FetchKycDetailsResp response = new FetchKycDetailsResp();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        Map<String, Object> additionalDetails = new LinkedHashMap<>();
        try {
            if (request.isEmpty()) {
                log.error("requestRowData is empty", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            requestData = new Gson().fromJson(request, FetchKycDetailsReq.class);
            if (requestData == null || requestData.getMeta() == null || requestData.getKycData() == null) {
                log.error("requestRowData is null", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            boolean verify = ApiVerifyClient.verify(requestData.getMeta(), "414892");
            if (!verify) {
                response.setStatus(false);
                response.setErrorMessage("Verify failed.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (requestData.getAuthentication().getToken() == null || requestData.getAuthentication().getToken().isBlank()) {
                throw new ApiErrorProperties("API-003");
            }
            if (requestData.getKycData().getUsername() == null || requestData.getKycData().getUsername().isBlank()) {
                throw new ApiErrorProperties("API-007");
            }
            if (requestData.getKycData().getPin() == null || requestData.getKycData().getPin().isBlank()) {
                throw new ApiErrorProperties("API-033");
            }

            /* Validate token */
            boolean token = TokenGenerator.validateJWT(requestData.getAuthentication().getToken());
            if (token) {
                String username = requestData.getKycData().getUsername();
                String pin = requestData.getKycData().getPin();
                Map<String, Object> checkUserCredentials = ApiSql.validateUsernameAndPin(username, pin);
                additionalDetails.put("applicationNo", "");
                additionalDetails.put("kycStatus", "");
                additionalDetails.put("kycType", "");
                additionalDetails.put("kycRole", "");
                additionalDetails.put("orgName", "");
                additionalDetails.put("orgType", "");
                additionalDetails.put("name", "");
                additionalDetails.put("mobile", "");
                additionalDetails.put("email", "");
                additionalDetails.put("dateOfBirth", "");
                additionalDetails.put("country", "");
                additionalDetails.put("city", "");
                additionalDetails.put("postalCode", "");
                additionalDetails.put("province", "");

                boolean userCredentialsStatus = (boolean) checkUserCredentials.getOrDefault("status", false);
                int kycId = (int) checkUserCredentials.getOrDefault("kyc_id", 0);
                String kycStatus = (String) checkUserCredentials.getOrDefault("statusname", "");
                String mobileNo = (String) checkUserCredentials.getOrDefault("mobile", "");
                additionalDetails.put("kycStatus", kycStatus);

                if (userCredentialsStatus) {
                    String orgName = (String) checkUserCredentials.getOrDefault("organization_name", "");
                    if (!orgName.isBlank()) {
                        int orgId = (int) checkUserCredentials.getOrDefault("org_id", 0);
                        boolean checkOrgIsOffline = ApiSql.isOrganizationOfflineActive(orgId);
                        if (!checkOrgIsOffline) {
                            ResponseEntity<?> checkUserPlans = subscriptionBasedPlan(requestData, response, kycId);
                            if (!response.isStatus()) {
                                return checkUserPlans;
                            }
                        }
                    } else {
                        ResponseEntity<?> checkUserPlans = subscriptionBasedPlan(requestData, response, kycId);
                        if (!response.isStatus()) {
                            return checkUserPlans;
                        }
                    }

                    if (kycId != 0) {
                        String transactionNumber = requestData.getMeta().getTxn();

                        // Check if transaction number has been utilized for this username
                        if (ApiAuthSessionSql.isTransactionUtilized(transactionNumber, username)) {
                            log.error("Transaction already utilized for this username", transactionNumber, new ApiErrorProperties("API-048"));
                            response.setStatus(false);
                            response.setErrorMessage("Txn utilized");
                            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }

                        // Extract user details from credentials check
                        int userType = (int) checkUserCredentials.getOrDefault("user_type", 0);
                        int userRole = (int) checkUserCredentials.getOrDefault("role", 0);
                        int orgId = (int) checkUserCredentials.getOrDefault("org_id", 0);
                        String applicationNo = CommonUtils.safeString(checkUserCredentials.get("application_no"));
                        String email = CommonUtils.safeString(checkUserCredentials.get("email"));

                        // Check maximum resend attempts
                        String resendBlockMessage = OtpServicesSql.isBlockedResendOtpsByTxnNumber(transactionNumber, mobileNo, "API_AUTH");
                        if (resendBlockMessage != null) {
                            log.error("OTP resend blocked - max attempts", transactionNumber, new ApiErrorProperties("API-047"));
                            response.setStatus(false);
                            response.setErrorMessage(resendBlockMessage);
                            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                        }

                        // Create authentication session (without txnId dependency)
                        ApiAuthSessionSql.createAuthSession(transactionNumber,
                            kycId, username, mobileNo, email, applicationNo, userType, userRole, orgId, ipAddress);

                        // Generate OTP
                        String otp = CommonUtils.generateOTP();
                        String otpExpiry = DateTimeUtils.addMinutesToCurrentTime(10);

                        // Store OTP in database using transaction number
                        OtpServicesSql.insertOtpDetailsByTxnNumber(transactionNumber, mobileNo, "API_AUTH", otp, 0, otpExpiry, ipAddress);

                        // Send OTP via SMS
                        StringBuilder smsBody = new StringBuilder();
                        SmsDetailsResponse smsDetails;
                        int smsID = 1;
                        smsDetails = CommonSql.fetchSMSDetails(smsID);
                        smsBody.append(smsDetails.getSmsContent());
                        smsBody.replace(smsBody.indexOf("##MobileOtp##"), smsBody.indexOf("##MobileOtp##") + "##MobileOtp##".length(), otp);
                        smsBody.replace(smsBody.indexOf("##Purpose##"), smsBody.indexOf("##Purpose##") + "##Purpose##".length(), "OTP Verification");
                        smsBody.replace(smsBody.indexOf("##CurrentTime##"), smsBody.indexOf("##CurrentTime##") + "##CurrentTime##".length(), otpExpiry);

                        String smsResult = UnifiedSmsService.sendSms(mobileNo, "", String.valueOf(smsBody), smsDetails.getTemplateID());

                        // Return simplified response
                        UserAuthenticateResp otpResponse = new UserAuthenticateResp();
                        otpResponse.setTransactionNumber(transactionNumber);
                        otpResponse.setStatus(true);
                        otpResponse.setMessage("OTP sent to registered mobile number.");

                        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(otpResponse));
                    } else {
                        response.setStatus(false);
                        response.setErrorMessage("No records with given username and pin");
                    }
                } else {
                    String errMsg = (String) checkUserCredentials.getOrDefault("errMsg", "");
                    response.setStatus(false);
                    response.setErrorMessage(errMsg);
                }
            } else {
                response.setStatus(false);
                response.setErrorMessage("Invalid Token");
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (ApiErrorProperties e) {
            response.setStatus(false);
            response.setErrorCode(e.getErrorCode());
            response.setErrorMessage(e.getErrorMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), "", e);
            response.setStatus(false);
            response.setErrorMessage("Unknown error : " + e.getLocalizedMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

}