package com.kyc.service.impl;

import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.config.AppProperties;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.model.api.Meta;
import com.kyc.service.sql.CommonSql;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class ApiVerifyClient {

    public static boolean verify(Meta req, String clientCode) throws ApiErrorProperties, Exception {
        boolean resp = false;
        if (req.getVer() == null || req.getVer().isEmpty()) {
            throw new ApiErrorProperties("API-036");
        }
        if (req.getTs() == null || req.getTs().isEmpty()) {
            throw new ApiErrorProperties("API-038");
        }
        if (req.getTxn() == null || req.getTxn().isEmpty()) {
            throw new ApiErrorProperties("API-039");
        }
        if (req.getHash() == null || req.getHash().isEmpty()) {
            throw new ApiErrorProperties("API-040");
        }
        boolean isValidTxn = CommonUtils.isValidTxn(req.getTxn());
        if (!isValidTxn) {
            throw new ApiErrorProperties("API-035");
        }
        if (!req.getVer().equalsIgnoreCase(AppProperties.masProps().getAPI_VERSION())) {
            throw new ApiErrorProperties("API-036");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

        try {
            Date d1 = sdf.parse(req.getTs());
            Date d2 = new Date();
            long diff = d2.getTime() - d1.getTime();
            String timeDifferenceStr = AppProperties.masProps().getTimeDiffrenceinSec();
            long timeDifferenceInt = Long.parseLong(timeDifferenceStr);
            if (diff > (timeDifferenceInt * 1000)) {
                throw new ApiErrorProperties("API-034");
            }

        } catch (ParseException ex) {
            throw new ApiErrorProperties("API-034");
        }

        if (clientCode == null || clientCode.isEmpty()) {
            throw new ApiErrorProperties("API-009", "clientCode cannot be empty.");
        }
        Map<String, Object> clientDetails = CommonSql.getClientDetails(clientCode);
        String clientSecret = (String) clientDetails.getOrDefault("secret_key", "");
        if (clientSecret == null || clientSecret.isEmpty()) {
            throw new ApiErrorProperties("API-010", "Client secret not found.");
        }
        String token = CodecUtils.sha256(req.getTxn() + req.getTs() + clientSecret);
        resp = req.getHash().equalsIgnoreCase(token);
        if (!resp) {
            throw new ApiErrorProperties("API-037");
        }
        return true;
    }

}