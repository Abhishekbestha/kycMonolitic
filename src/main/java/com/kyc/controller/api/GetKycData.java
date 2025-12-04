package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.model.api.FetchKycDetailsResp;
import com.kyc.model.api.GetKycDataReq;
import com.kyc.model.kyc.InternalJson;
import com.kyc.service.impl.ApiVerifyClient;
import com.kyc.service.sql.ApiAuthSessionSql;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.MySqlAccess;
import com.kyc.service.sql.OtpServicesSql;
import com.kyc.validators.InputValidator;
import com.kyc.validators.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class GetKycData {

    private static final Logger<Class<?>> log = new LoggerFactory<>(GetKycData.class);

    @PostMapping("/api/getKycData")
    public ResponseEntity<?> getKycData(@RequestBody String request, HttpServletRequest httpServletRequest) {
        Gson gson = new Gson();
        GetKycDataReq requestData;
        FetchKycDetailsResp response = new FetchKycDetailsResp();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        try {
            // 1. Parse and validate request
            if (request.isEmpty()) {
                log.error("Request is empty", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }

            requestData = gson.fromJson(request, GetKycDataReq.class);
            if (requestData == null || requestData.getMeta() == null || requestData.getOtpData() == null) {
                log.error("Request data is null", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }

            // 2. Validate meta (hash, timestamp, version)
            boolean verify = ApiVerifyClient.verify(requestData.getMeta(), "414892");
            if (!verify) {
                response.setStatus(false);
                response.setErrorMessage("Verify failed.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // 3. Validate OTP format
            String otp = requestData.getOtpData().getOtp();
            if (otp == null || otp.isBlank()) {
                log.error("OTP is empty", "", new ApiErrorProperties("API-045"));
                throw new ApiErrorProperties("API-045");
            }

            ValidationResult otpValidation = InputValidator.validateOTP(otp);
            if (!otpValidation.isValid()) {
                log.error("Invalid OTP format", "", new ApiErrorProperties("API-041"));
                throw new ApiErrorProperties("API-041");
            }

            // 4. Get session
            String txnNumber = requestData.getMeta().getTxn();

            Map<String, Object> session = ApiAuthSessionSql.getAuthSessionByTxnNumber(txnNumber);
            if (session == null || session.isEmpty()) {
                log.error("Session not found", txnNumber, new ApiErrorProperties("API-043"));
                throw new ApiErrorProperties("API-043");
            }

            // 5. Check session expiry
            if (ApiAuthSessionSql.isSessionExpired(txnNumber)) {
                log.error("Session expired", txnNumber, new ApiErrorProperties("API-043"));
                throw new ApiErrorProperties("API-043");
            }

            // 6. Check OTP blocking
            String blockMessage = OtpServicesSql.isBlockedFailedAttemptsByTxnNumber(txnNumber, "", "API_AUTH");
            if (blockMessage != null) {
                log.error("OTP attempts blocked", txnNumber, new ApiErrorProperties("API-044"));
                throw new ApiErrorProperties("API-044");
            }

            // 7. Validate OTP
            Map<String, Object> otpDetails = OtpServicesSql.fetchOtpDetailsByTxnNumber(txnNumber, "API_AUTH", otp);

            if (otpDetails == null) {
                // Log failed attempt
                OtpServicesSql.insertOtpAttemptByTxnNumber(txnNumber, (String) session.get("mobile_number"),
                                               "API_AUTH", otp, 0, ipAddress);
                log.error("Invalid OTP", txnNumber, new ApiErrorProperties("API-041"));
                throw new ApiErrorProperties("API-041");
            }

            // 8. Check OTP expiry
            String expiresAt = (String) otpDetails.get("expires_at");
            if (DateTimeUtils.isPastTime(expiresAt)) {
                OtpServicesSql.insertOtpAttemptByTxnNumber(txnNumber, (String) session.get("mobile_number"),
                                               "API_AUTH", otp, 0, ipAddress);
                log.error("OTP expired", txnNumber, new ApiErrorProperties("API-042"));
                throw new ApiErrorProperties("API-042");
            }

            // 9. Mark OTP as used and session as validated
            String validatedTime = DateTimeUtils.getCurrentDateTime();
            String mobileNumber = (String) session.get("mobile_number");

            OtpServicesSql.updateOtpIsUsedByTxnNumber(txnNumber, validatedTime, true);
            OtpServicesSql.insertOtpAttemptByTxnNumber(txnNumber, mobileNumber, "API_AUTH", otp, 1, ipAddress);
            ApiAuthSessionSql.markSessionValidated(txnNumber);

            // Clear all OTP records for this transaction to reset resend counter
            OtpServicesSql.clearOtpRecordsAfterValidation(txnNumber, mobileNumber, "API_AUTH");

            // 10. Fetch and return KYC data (same logic as original userAuthenticate)
            int kycId = (int) session.get("kyc_id");
            String kycJsonData = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycJsonData, InternalJson.class);

            // Extract details based on user type/role
            Map<String, Object> additionalDetails = new LinkedHashMap<>();
            additionalDetails.put("applicationNo", CommonUtils.safeString(session.get("application_no")));
            additionalDetails.put("kycStatus", "");
            additionalDetails.put("kycType", "");
            additionalDetails.put("kycRole", "");
            additionalDetails.put("orgName", "");
            additionalDetails.put("orgType", "");
            additionalDetails.put("name", "");
            additionalDetails.put("mobile", CommonUtils.safeString(session.get("mobile_number")));
            additionalDetails.put("email", CommonUtils.safeString(session.get("email")));
            additionalDetails.put("dateOfBirth", "");
            additionalDetails.put("country", "");
            additionalDetails.put("city", "");
            additionalDetails.put("postalCode", "");
            additionalDetails.put("province", "");

            int userType = (int) session.get("user_type");
            int userRole = (int) session.get("user_role");

            // Extract details based on user type and role
            if (userType == 1) {
                // Individual user
                if (internalJson.getKycDetails() != null && internalJson.getKycDetails().getIndividualApplicantDetails() != null) {
                    additionalDetails.put("name", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getName()));
                    additionalDetails.put("dateOfBirth", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getDateOfBirth()));
                    additionalDetails.put("country", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getCountryCode()));
                    additionalDetails.put("city", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getCity()));
                    additionalDetails.put("postalCode", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getPostalCode()));
                    additionalDetails.put("province", CommonUtils.safeString(internalJson.getKycDetails().getIndividualApplicantDetails().getProvince()));
                    additionalDetails.put("kycType", "Individual");
                }
            } else if (userType == 2 && userRole == 2) {
                // Organization Applicant
                if (internalJson.getKycDetails() != null && internalJson.getKycDetails().getOrganizationApplicantDetails() != null) {
                    additionalDetails.put("name", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getName()));
                    additionalDetails.put("dateOfBirth", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getDateOfBirth()));
                    additionalDetails.put("country", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getCountryCode()));
                    additionalDetails.put("city", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getCity()));
                    additionalDetails.put("postalCode", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getPostalCode()));
                    additionalDetails.put("province", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationApplicantDetails().getProvince()));
                    additionalDetails.put("kycType", "Organization");
                    additionalDetails.put("kycRole", "Applicant");
                }
                if (internalJson.getKycDetails() != null && internalJson.getKycDetails().getOrganizationDetails() != null) {
                    additionalDetails.put("orgName", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationDetails().getOrgName()));
                    additionalDetails.put("orgType", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationDetails().getOrgType()));
                }
            } else if (userType == 2 && userRole == 1) {
                // Organization Authorized Signatory
                if (internalJson.getKycDetails() != null && internalJson.getKycDetails().getOrganizationAuthSignatoryDetails() != null) {
                    additionalDetails.put("name", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getName()));
                    additionalDetails.put("dateOfBirth", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getDateOfBirth()));
                    additionalDetails.put("country", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getCountryCode()));
                    additionalDetails.put("city", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getCity()));
                    additionalDetails.put("postalCode", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getPostalCode()));
                    additionalDetails.put("province", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationAuthSignatoryDetails().getProvince()));
                    additionalDetails.put("kycType", "Organization");
                    additionalDetails.put("kycRole", "AuthSignatory");
                }
                if (internalJson.getKycDetails() != null && internalJson.getKycDetails().getOrganizationDetails() != null) {
                    additionalDetails.put("orgName", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationDetails().getOrgName()));
                    additionalDetails.put("orgType", CommonUtils.safeString(internalJson.getKycDetails().getOrganizationDetails().getOrgType()));
                }
            }

            // Get KYC status from database
            String kycStatus = CommonSql.getKycStatus(kycId);
            additionalDetails.put("kycStatus", kycStatus);

            response.setTransactionNumber(txnNumber);
            response.setStatus(true);
            response.setDetails(additionalDetails);

            log.debug("OTP validated successfully", txnNumber);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));

        } catch (ApiErrorProperties e) {
            response.setStatus(false);
            response.setErrorCode(e.getErrorCode());
            response.setErrorMessage(e.getErrorMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), "", e);
            response.setStatus(false);
            response.setErrorMessage("Unknown error: " + e.getLocalizedMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }


}
