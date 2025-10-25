package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.model.api.GenerateTokenReq;
import com.kyc.model.api.GenerateTokenResp;
import com.kyc.model.api.Meta;
import com.kyc.service.impl.ApiVerifyClient;
import com.kyc.utils.TokenGenerator;
import com.kyc.utils.config.ApiErrorProperties;
import com.kyc.utils.logs.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.logging.Level;

@RestController
public class GenerateToken {

    private static LoggerFactory<?> log = null;

    @Autowired
    public GenerateToken(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @PostMapping("/api/generateToken")
    public static ResponseEntity<?> createToken(@RequestBody String request) {
        Gson gson = new Gson();
        GenerateTokenReq requestData = new GenerateTokenReq();
        GenerateTokenResp response = new GenerateTokenResp();
        try {
            if (request.isEmpty()) {
                log.error("requestRowData is empty", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            requestData = new Gson().fromJson(request, GenerateTokenReq.class);
            if (requestData == null || requestData.getMeta() == null || requestData.getRequest() == null) {
                log.error("requestRowData is null", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }
            log.debug("------------------------------------------------------------------------------------------------------------------------------------------------------\n", "");

            boolean verify = ApiVerifyClient.verify(requestData.getMeta(), requestData.getRequest().getClientCode());
            if (verify) {
                String jwtToken = TokenGenerator.createApiJwt(gson.toJson(requestData));
                response.setMeta(new Meta(requestData.getMeta().getTxn()));
                response.setResponse(new GenerateTokenResp.Response(jwtToken));
                return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            } else {
                response.setMeta(new Meta(requestData.getMeta().getTxn(), "Verify failed."));
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        } catch (ApiErrorProperties e) {
            if (requestData != null) {
                if (requestData.getMeta() == null) {
                    try {
                        response.setMeta(new Meta("", e.getErrorCode(), e.getErrorMessage()));
                    } catch (Exception ex) {
                        java.util.logging.Logger.getLogger(GenerateToken.class.getName()).log(Level.SEVERE, null, ex);
                    }
                } else {
                    try {
                        response.setMeta(new Meta(requestData.getMeta().getTxn(), e.getErrorCode(), e.getErrorMessage()));
                    } catch (Exception ex) {
                        java.util.logging.Logger.getLogger(GenerateToken.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            } else {
                try {
                    ApiErrorProperties error = new ApiErrorProperties("API-999", "Unknown error: " + e.getLocalizedMessage());
                    response.setMeta(new Meta("", error.getErrorCode(), error.getErrorMessage()));
                } catch (Exception ex) {
                    java.util.logging.Logger.getLogger(GenerateToken.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        } catch (Exception e) {
            if (requestData != null) {
                if (requestData.getMeta() == null) {
                    try {
                        ApiErrorProperties error = new ApiErrorProperties("API-999", "Unknown error: " + e.getLocalizedMessage());
                        response.setMeta(new Meta("", error.getErrorCode(), error.getErrorMessage()));
                    } catch (Exception ex) {
                        java.util.logging.Logger.getLogger(GenerateToken.class.getName()).log(Level.SEVERE, null, ex);
                    }
                } else {
                    try {
                        ApiErrorProperties error = new ApiErrorProperties("API-999", "Unknown error: " + e.getLocalizedMessage());
                        response.setMeta(new Meta(requestData.getMeta().getTxn(), error.getErrorCode(), error.getErrorMessage()));
                    } catch (Exception ex) {
                        java.util.logging.Logger.getLogger(GenerateToken.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            } else {
                try {
                    ApiErrorProperties error = new ApiErrorProperties("API-999");
                    response.setMeta(new Meta("", error.getErrorCode(), error.getErrorMessage()));
                } catch (Exception ex) {
                    java.util.logging.Logger.getLogger(GenerateToken.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

}