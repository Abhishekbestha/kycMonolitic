package com.kyc.service.impl;

import com.kyc.model.api.Meta;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.MassProperties;
import com.kyc.utils.CodecUtils;
import com.kyc.utils.CommonUtils;
import com.kyc.utils.config.ApiErrorProperties;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class ApiVerifyClient {

    public static boolean verify(Meta req, String clientCode) throws ApiErrorProperties, Exception {
        boolean resp = false;
        MassProperties conf = MassProperties.getConfigurations();
        if (req.getVer() == null || req.getVer().isEmpty()) {
            throw new ApiErrorProperties("API-002");
        }
        if (req.getTs() == null || req.getTs().isEmpty()) {
            throw new ApiErrorProperties("API-009");
        }
        if (req.getTxn() == null || req.getTxn().isEmpty()) {
            throw new ApiErrorProperties("API-007");
        }
        if (req.getHash() == null || req.getHash().isEmpty()) {
            throw new ApiErrorProperties("API-008");
        }
        boolean isValidTxn = CommonUtils.isValidTxn(req.getTxn());
        if (!isValidTxn) {
            throw new ApiErrorProperties("API-005");
        }
        if (!req.getVer().equalsIgnoreCase(conf.getAPI_VERSION())) {
            throw new ApiErrorProperties("API-002");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

        try {
            Date d1 = sdf.parse(req.getTs());
            Date d2 = new Date();
            long diff = d2.getTime() - d1.getTime();
            String timeDifferenceStr = conf.getTimeDiffrenceinSec();
            long timeDifferenceInt = Long.parseLong(timeDifferenceStr);
            if (diff > (timeDifferenceInt * 1000)) {
                throw new ApiErrorProperties("API-003");
            }

        } catch (ParseException ex) {
            throw new ApiErrorProperties("API-004");
        }

        if (clientCode == null || clientCode.isEmpty()) {
            throw new ApiErrorProperties("API-009", "clientCode cannot be empty.");
        }
        Map<String, Object> clientDetails = CommonSql.getClientDetails(clientCode);
        String clientSecret = (String) clientDetails.getOrDefault("secret_key", "");
        if(clientSecret == null || clientSecret.isEmpty()) {
            throw new ApiErrorProperties("API-010", "Client secret not found.");
        }
        String token = CodecUtils.sha256(req.getTxn() + req.getTs() + clientSecret);
        resp = req.getHash().equalsIgnoreCase(token);
        if (!resp) {
            throw new ApiErrorProperties("API-008");
        }
        return true;
    }

}