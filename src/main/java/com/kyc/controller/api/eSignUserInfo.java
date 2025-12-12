package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.TokenGenerator;
import com.kyc.model.api.FetchKycDetailsReq;
import com.kyc.model.api.FetchKycDetailsResp;
import com.kyc.model.kyc.InternalJson;
import com.kyc.service.impl.ApiVerifyClient;
import com.kyc.service.sql.ApiSql;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.SubscriberSql;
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
public class eSignUserInfo {

    private static final Logger<Class<?>> log = new LoggerFactory<>(eSignUserInfo.class);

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

    @PostMapping("/api/eSignUserInfo")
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
                        } else {
                            response.setStatus(true);
                        }
                    } else {
                        ResponseEntity<?> checkUserPlans = subscriptionBasedPlan(requestData, response, kycId);
                        if (!response.isStatus()) {
                            return checkUserPlans;
                        }
                    }

                    if (kycId != 0) {
                        String kycGetJson = CommonSql.getKycJson(kycId);
                        InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

                        additionalDetails.put("applicationNo", CommonUtils.safeString(checkUserCredentials.get("application_no")));
                        additionalDetails.put("kycStatus", CommonUtils.safeString(checkUserCredentials.get("statusname")));
                        additionalDetails.put("kycType", CommonUtils.safeString(checkUserCredentials.get("kyc_type")));
                        additionalDetails.put("kycRole", CommonUtils.safeString(checkUserCredentials.get("kyc_role")));
                        additionalDetails.put("orgName", CommonUtils.safeString(checkUserCredentials.get("organization_name")));
                        additionalDetails.put("orgType", CommonUtils.safeString(checkUserCredentials.get("org_type")));
                        additionalDetails.put("name", CommonUtils.safeString(checkUserCredentials.get("name")));
                        additionalDetails.put("mobile", CommonUtils.safeString(checkUserCredentials.get("mobile")));
                        additionalDetails.put("email", CommonUtils.safeString(checkUserCredentials.get("email")));

                        int userRole = (int) checkUserCredentials.getOrDefault("user_type", 0);
                        int role = (int) checkUserCredentials.getOrDefault("role", 0);

                        if (userRole == 1) {
                            additionalDetails.put("dateOfBirth", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getDateOfBirth()));
                            additionalDetails.put("country", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getCountryCode()));
                            additionalDetails.put("city", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getCity()));
                            additionalDetails.put("postalCode", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getPostalCode()));
                            additionalDetails.put("province", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getProvince()));
                        } else if (userRole == 2 && role == 2) {
                            additionalDetails.put("dateOfBirth", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getDateOfBirth()));
                            additionalDetails.put("country", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getCountryCode()));
                            additionalDetails.put("city", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getCity()));
                            additionalDetails.put("postalCode", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getPostalCode()));
                            additionalDetails.put("province", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getProvince()));
                        } else if (userRole == 2 && role == 1) {
                            additionalDetails.put("dateOfBirth", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getDateOfBirth()));
                            additionalDetails.put("country", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getCountryCode()));
                            additionalDetails.put("city", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getCity()));
                            additionalDetails.put("postalCode", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getPostalCode()));
                            additionalDetails.put("province", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getProvince()));
                        }
                        response.setDetails(additionalDetails);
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