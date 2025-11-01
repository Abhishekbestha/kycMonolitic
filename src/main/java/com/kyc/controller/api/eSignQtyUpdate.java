package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.model.api.eSignQtyReq;
import com.kyc.model.api.eSignQtyResp;
import com.kyc.service.impl.ApiVerifyClient;
import com.kyc.service.sql.ApiSql;
import com.kyc.utils.config.ApiErrorProperties;
import com.kyc.utils.logs.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class eSignQtyUpdate {

    private static LoggerFactory<?> log = null;

    @Autowired
    public eSignQtyUpdate(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @PostMapping("/api/eSignQtyUpdate")
    public static ResponseEntity<?> updateEsignQty(@RequestBody String request) {
        Gson gson = new Gson();
        eSignQtyReq requestData = new eSignQtyReq();
        eSignQtyResp response = new eSignQtyResp();
        try {
            if (request.isEmpty()) {
                log.error("requestRowData is empty", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            requestData = new Gson().fromJson(request, eSignQtyReq.class);
            if (requestData == null || requestData.getMeta() == null || requestData.getRequest() == null) {
                log.error("requestRowData is null", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            if (requestData.getRequest().getUsername() == null || requestData.getRequest().getUsername().isBlank()) {
                throw new ApiErrorProperties("API-007");
            }

            boolean verify = ApiVerifyClient.verify(requestData.getMeta(), "414892");
            if (!verify) {
                response.setStatus(false);
                response.setErrorMessage("Verify failed.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            String username = requestData.getRequest().getUsername();
            Map<String, Object> checkUser = ApiSql.validateUsername(username);
            boolean userCredentialsStatus = (boolean) checkUser.getOrDefault("status", false);
            int kycId = (int) checkUser.getOrDefault("kyc_id", 0);
            String mobileNo = (String) checkUser.getOrDefault("mobile", "");
            if (userCredentialsStatus) {
                int orgId = (int) checkUser.getOrDefault("org_id", 0);
                boolean checkOrgIsOffline = ApiSql.isOrganizationOfflineActive(orgId);
                if(checkOrgIsOffline){
                    ApiSql.insertWebhookTxnRecord(requestData.getMeta().getTxn(), kycId);
                    response.setStatus(true);
                    response.setDetails(Map.of("stockMessage", "Offline plan is enabled."));
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                boolean checkForSubscriptionPlan = ApiSql.hasSubscriptionActivePlan(mobileNo);
                if(checkForSubscriptionPlan) {
                    ApiSql.insertWebhookTxnRecord(requestData.getMeta().getTxn(), kycId);
                    response.setStatus(true);
                    response.setDetails(Map.of("stockMessage", "Subscription plan is active."));
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                } else {
                    Map<String, Object> checkStock = ApiSql.checkStockAvailability(kycId);
                    boolean stockStatus = (boolean) checkStock.getOrDefault("status", false);
                    String stockMsg = (String) checkStock.getOrDefault("msg", "");
                    if (stockStatus) {
                        ApiSql.updateStockUtilizedQty(kycId, 1, "");
                        ApiSql.insertWebhookTxnRecord(requestData.getMeta().getTxn(), kycId);
                        response.setStatus(true);
                        response.setDetails(Map.of("stockMessage", stockMsg));
                        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                    } else {
                        response.setStatus(false);
                        response.setErrorMessage(stockMsg);
                        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                    }
                }
            } else {
                response.setStatus(false);
                response.setErrorMessage("Invalid username");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (ApiErrorProperties e) {
            response.setStatus(false);
            response.setErrorMessage(e.getErrorMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorMessage("Unknown error : " + e.getLocalizedMessage());
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

}
