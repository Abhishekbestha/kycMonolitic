package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.core.config.AppProperties;
import com.kyc.core.logs.Logger;
import com.kyc.model.api.InitTxnResponse;
import com.kyc.model.api.InitiateTxnReq;
import com.kyc.service.impl.ApiVerifyClient;
import com.kyc.service.sql.ApiSql;
import com.kyc.service.sql.OrganizationSql;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.core.utils.TokenGenerator;
import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.logs.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.Map;

@RestController
public class TransactionInit {

    private static final Logger<Class<?>> log = new LoggerFactory<>(TransactionInit.class);

    @PostMapping("/api/initiateTxn")
    public static ResponseEntity<?> initiateTxn(@RequestBody String request, HttpServletRequest httpServletRequest) {
        Gson gson = new Gson();
        InitiateTxnReq requestData;
        InitTxnResponse response = new InitTxnResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            if (request.isEmpty()) {
                log.error("requestRowData is empty", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            requestData = new Gson().fromJson(request, InitiateTxnReq.class);
            if (requestData == null || requestData.getMeta() == null || requestData.getRequest() == null) {
                log.error("requestRowData is null", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            boolean verify = ApiVerifyClient.verify(requestData.getMeta(), "414892");
            if (!verify) {
                response.setStatus(false);
                response.setErrorMessage("Verify failed.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (requestData.getRequest().getAuthentication().getClientCode() == null || requestData.getRequest().getAuthentication().getClientCode().isBlank()) {
                throw new ApiErrorProperties("API-009");
            }
            if (requestData.getRequest().getAuthentication().getToken() == null || requestData.getRequest().getAuthentication().getToken().isBlank()) {
                throw new ApiErrorProperties("API-003");
            }
            int workFlowId;
            String orgName = requestData.getRequest().getPersonalDetails().getOrgDetails().getName();
            if (requestData.getRequest().getWorkflowDetails().getWorkflowid() == null || requestData.getRequest().getWorkflowDetails().getWorkflowid().isBlank()) {
                throw new ApiErrorProperties("API-004");
            } else {
                workFlowId = ApiSql.fetchWorkflowID(requestData.getRequest().getWorkflowDetails().getWorkflowid());
                if (workFlowId == 0) {
                    throw new ApiErrorProperties("API-005");
                }
                if (requestData.getRequest().getWorkflowDetails().getWorkflowid().equalsIgnoreCase("688fcb77") || requestData.getRequest().getWorkflowDetails().getWorkflowid().equalsIgnoreCase("2fdfga1c")) {
                    if (orgName.isBlank()) {
                        throw new ApiErrorProperties("API-006");
                    }
                }
                if (requestData.getRequest().getWorkflowDetails().getWorkflowid().equalsIgnoreCase("51aa13d8")) {
                    String username = requestData.getRequest().getPersonalDetails().getUsername().getValue();
                    if (username.isBlank()) {
                        throw new ApiErrorProperties("API-007");
                    }
                }
            }

            if (!requestData.getRequest().getPersonalDetails().getMobileNumber().isVerificationRequired()) {
                if (requestData.getRequest().getPersonalDetails().getMobileNumber().getValue().isBlank()) {
                    throw new ApiErrorProperties("API-011");
                }
            }

            if (!requestData.getRequest().getPersonalDetails().getEmailID().isVerificationRequired()) {
                if (requestData.getRequest().getPersonalDetails().getEmailID().getValue().isBlank()) {
                    throw new ApiErrorProperties("API-010");
                }
            }

            // Set default LankaPay ISD code (+94) if not provided
            String isdCode = requestData.getRequest().getPersonalDetails().getMobileNumber().getIsdCode();
            if (isdCode == null || isdCode.isBlank()) {
                requestData.getRequest().getPersonalDetails().getMobileNumber().setIsdCode("+94");
            }

            String workflowCode = requestData.getRequest().getWorkflowDetails().getWorkflowid();
            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(orgName);
            int orgStatus = (int) fetchOrgDetails.getOrDefault("organizationStatus", 0);
            String orgStatusMsg = (String) fetchOrgDetails.getOrDefault("orgStatusMsg", "");
            if (orgStatus == 1 || orgStatus == 3) { // Organization Pending or organization Rejected
                response.setStatus(false);
                response.setErrorMessage(orgStatusMsg);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (workflowCode.equalsIgnoreCase("d90re4s1") && orgStatus == 2) {
                response.setStatus(false);
                response.setErrorMessage(orgStatusMsg);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            } else if (workflowCode.equalsIgnoreCase("688fcb77") || workflowCode.equalsIgnoreCase("2fdfga1c")) {
                if (orgStatus == 0) { // no org records
                    response.setStatus(false);
                    response.setErrorMessage(orgStatusMsg);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }

            /* Validate token */
            boolean token = TokenGenerator.validateJWT(requestData.getRequest().getAuthentication().getToken());
            if (token) {
                Map<String, Object> verifyTxn = ApiSql.transactionRecordEntry(requestData, CommonUtils.getClientIpAddr(httpServletRequest));
                boolean transactionStatus = (boolean) verifyTxn.get("status");
                if (transactionStatus) {
                    int txnId = (int) verifyTxn.get("txnId");
                    String txn = requestData.getMeta().getTxn();
                    String timeStamp = DateTimeUtils.getCurrentDateTime();
                    String txnref = CodecUtils.AesEncrypt(txn + "|" + timeStamp, AppProperties.masProps().getAES_KEY());

                    ApiSql.insertTxnConfig(requestData, txnId, workFlowId, ipAddress);
                    response.setStatus(true);
                    assert txnref != null;
                    response.setTxnref(Base64.getEncoder().encodeToString(txnref.getBytes()));
                    return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                } else {
                    String errorMessage = (String) verifyTxn.get("message");
                    throw new ApiErrorProperties("API-022", errorMessage);
                }
            } else {
                throw new ApiErrorProperties("API-008");
            }
        } catch (ApiErrorProperties e) {
            response.setStatus(false);
            response.setErrorCode(e.getErrorCode());
            response.setErrorMessage(e.getErrorMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            response.setStatus(false);
            ApiErrorProperties error = new ApiErrorProperties("API-999", "Unknown error: " + e.getLocalizedMessage());
            response.setErrorCode(error.getErrorCode());
            response.setErrorMessage(error.getErrorMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

}