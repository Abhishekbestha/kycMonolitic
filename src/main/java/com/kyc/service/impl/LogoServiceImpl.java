package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.core.logs.Logger;
import com.kyc.model.api.WebResponse;
import com.kyc.service.sql.CommonSql;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.service.sql.TransactionsSql;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class LogoServiceImpl {

    public static ResponseEntity<?> getLogos(String txn, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
//            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
//            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
//            if (fetchBaseDataStatus == 0) {
//                response.setStatus(false);
//                response.setMessage("Invalid session." + fetchBaseData.getOrDefault("kycId", 0) + " | "+txn);
//                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
//            }
//            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);

            long txnId = TransactionsSql.getIdByTransactionNumber(txn);
            Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
            String leftLogo = Objects.equals(fetchTxnConfig.get("left_logo_template_id"), "") ? "e4a1efd2760249b79b08d014cbcb8d9c" : (String) fetchTxnConfig.get("left_logo_template_id");
            String rightLogo = Objects.equals(fetchTxnConfig.get("right_logo_template_id"), "") ? "e4a1efd2760249b79b08d014cbcb8d9c" : (String) fetchTxnConfig.get("right_logo_template_id");
            response.setStatus(true);
            additionalDetails.put("leftLogoTemplateID", leftLogo);
            additionalDetails.put("rightLogoTemplateID", rightLogo);
            response.getDetails().setAdditionalDetails(additionalDetails);
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-014");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

}