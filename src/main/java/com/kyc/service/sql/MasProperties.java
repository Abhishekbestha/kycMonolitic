package com.kyc.service.sql;

import com.kyc.core.config.ApplicationContextProvider;
import com.kyc.core.utils.CommonUtils;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

@Data
@NoArgsConstructor
@Component
@DependsOn({"propertyInputs", "loggerFactory", "mySqlAccess"})
@Order(4)  // Fourth: Load MasProperties from database (needs MySQL connection)
public class MasProperties {

    static final String currentClassName = "MasProperties";
    private static MasProperties cachedInstance;

    private String COMMSERVER_SENDSMS_URL;
    private String COMMSERVER_SMS_ACCOUNT_ID;
    private String COMMSERVER_SMS_ACCOUNT_ID_FOREIGN;
    private String COMMSERVER_SMS_APPCODE;
    private String COMMSERVER_SMS_APPLICATION_ID;
    private String COMMSERVER_SMS_AUTHKEY;
    private String COMMSERVER_SMS_REQUESTVER;
    private String COMMSERVER_SENDEMAILMIME_URLV2;
    private String COMMSERVER_SENDEMAILMIME_URL;
    private String COMMSERVER_SENDEMAIL_URL;
    private String COMMSERVER_FROMEMAILNAME;
    private String COMMSERVER_FROMEMAILID;
    private String COMMSERVER_EMAIL_REQUESTVER;
    private String COMMSERVER_EMAIL_AUTHKEY;
    private String COMMSERVER_EMAIL_APPLICATIONID;
    private String COMMSERVER_EMAIL_APPCODE;
    private String VIDEO_LIVENESS_URL;
    private String VIDEO_LIVENESS_TOKEN;
    private String VIDEO_LIVENESS_BUCKET_NAME;
    private String IMAGE_LIVENESS_URL;
    private String API_VERSION;
    private String API_KEY;
    private String TimeDiffrenceinSec;
    private String ConfigToken;
    private String BASE_URL_FOR_API;
    private String APPROVERLEVEL;
    private String EID_AUTHORIZE;
    private String AES_KEY;
    private String BASE_PATH_KYC;
    private String LOGS_ENABLE;
    private String STORE_TO_S3;
    private String PROXY_ENABLE;
    private String PROXY_HOST;
    private String PROXY_PORT;
    private String PROXY_USERNAME;
    private String PROXY_PASSWORD;
    private String BASE_URL_KYC;
    private String SMTP_HOST;
    private String SMTP_PORT;
    private String SMTP_USERNAME;
    private String SMTP_PASSWORD;
    private String RICH_COMMUNICATION_SMS_URL;
    private String COMM_SERVER_ENABLE;
    private String COMMON_PFX;
    private String COMMON_PFX_ALIAS;
    private String COMMON_PFX_PWD;
    private String MAX_OTP_RESEND;
    private String MAX_OTP_WRONG_ATTEMPTS;
    private String OTP_BLOCK_WINDOW_MINUTES;
    private String RICH_COMMUNICATION_SMS_CLIENT_REF;
    private String RICH_COMMUNICATION_SMS_CLIENT_MASK;
    private String RICH_COMMUNICATION_SMS_CAMPAIGN_NAME;
    private String GRACE_PERIOD_RENEWAL;

    public static synchronized MasProperties getInstance() {
        if (cachedInstance == null) {
            cachedInstance = ApplicationContextProvider.getBean(MasProperties.class);
        }
        return cachedInstance;
    }

    public static synchronized MasProperties reloadConfig() {
        MasProperties springBean = ApplicationContextProvider.getBean(MasProperties.class);
        springBean.loadProperties();
        cachedInstance = springBean; // Update cached instance
        return springBean;
    }

    @PostConstruct
    public void loadProperties() {
        HashMap<String, String> map = new HashMap<>();
        ResultSet rs;
        try {
            String query = "SELECT * FROM mas_properties where isactive = 1;";
            try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
                 PreparedStatement pst = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                rs = pst.executeQuery();
                while (rs.next()) {
                    String name = rs.getString("Name") != null ? rs.getString("Name").trim() : "";
                    String val = rs.getString("Value") != null ? rs.getString("Value").trim() : "";
                    map.put(name, val);
                }
            }
            this.COMMSERVER_SENDSMS_URL = map.get("COMMSERVER_SENDSMS_URL");
            this.COMMSERVER_SMS_ACCOUNT_ID = map.get("COMMSERVER_SMS_ACCOUNT_ID");
            this.COMMSERVER_SMS_ACCOUNT_ID_FOREIGN = map.get("COMMSERVER_SMS_ACCOUNT_ID_FOREIGN");
            this.COMMSERVER_SMS_APPCODE = map.get("COMMSERVER_SMS_APPCODE");
            this.COMMSERVER_SMS_APPLICATION_ID = map.get("COMMSERVER_SMS_APPLICATION_ID");
            this.COMMSERVER_SMS_AUTHKEY = map.get("COMMSERVER_SMS_AUTHKEY");
            this.COMMSERVER_SMS_REQUESTVER = map.get("COMMSERVER_SMS_REQUESTVER");
            this.COMMSERVER_SENDEMAILMIME_URLV2 = map.get("COMMSERVER_SENDEMAILMIME_URLV2");
            this.COMMSERVER_SENDEMAILMIME_URL = map.get("COMMSERVER_SENDEMAILMIME_URL");
            this.COMMSERVER_SENDEMAIL_URL = map.get("COMMSERVER_SENDEMAIL_URL");
            this.COMMSERVER_FROMEMAILNAME = map.get("COMMSERVER_FROMEMAILNAME");
            this.COMMSERVER_FROMEMAILID = map.get("COMMSERVER_FROMEMAILID");
            this.COMMSERVER_EMAIL_REQUESTVER = map.get("COMMSERVER_EMAIL_REQUESTVER");
            this.COMMSERVER_EMAIL_AUTHKEY = map.get("COMMSERVER_EMAIL_AUTHKEY");
            this.COMMSERVER_EMAIL_APPLICATIONID = map.get("COMMSERVER_EMAIL_APPLICATIONID");
            this.COMMSERVER_EMAIL_APPCODE = map.get("COMMSERVER_EMAIL_APPCODE");
            this.VIDEO_LIVENESS_URL = map.get("VIDEO_LIVENESS_URL");
            this.VIDEO_LIVENESS_TOKEN = map.get("VIDEO_LIVENESS_TOKEN");
            this.VIDEO_LIVENESS_BUCKET_NAME = map.get("VIDEO_LIVENESS_BUCKET_NAME");
            this.IMAGE_LIVENESS_URL = map.get("IMAGE_LIVENESS_URL");
            this.API_VERSION = map.get("API_VERSION");
            this.API_KEY = map.get("API_KEY");
            this.TimeDiffrenceinSec = map.get("TimeDiffrenceinSec");
            this.ConfigToken = map.get("ConfigToken");
            this.BASE_URL_FOR_API = map.get("BASE_URL_FOR_API");
            this.BASE_URL_KYC = map.get("BASE_URL_KYC");
            this.APPROVERLEVEL = map.get("APPROVERLEVEL");
            this.AES_KEY = map.get("AES_KEY") != null ? map.get("AES_KEY").trim() : "";
            this.BASE_PATH_KYC = map.get("BASE_PATH_KYC");
            this.LOGS_ENABLE = map.get("LOGS_ENABLE");
            this.STORE_TO_S3 = map.get("STORE_TO_S3");
            this.PROXY_ENABLE = map.get("PROXY_ENABLE");
            this.PROXY_HOST = map.get("PROXY_HOST");
            this.PROXY_PORT = map.get("PROXY_PORT") == null || map.get("PROXY_PORT").isBlank() ? "0" : map.get("PROXY_PORT");
            this.PROXY_USERNAME = map.get("PROXY_USERNAME");
            this.PROXY_PASSWORD = map.get("PROXY_PASSWORD");
            this.SMTP_HOST = map.get("SMTP_HOST");
            this.SMTP_PORT = map.get("SMTP_PORT");
            this.SMTP_USERNAME = map.get("SMTP_USERNAME");
            this.SMTP_PASSWORD = map.get("SMTP_PASSWORD");
            this.RICH_COMMUNICATION_SMS_URL = map.get("RICH_COMMUNICATION_SMS_URL");
            this.COMM_SERVER_ENABLE = map.get("COMM_SERVER_ENABLE");
            this.COMMON_PFX = map.get("COMMON_PFX");
            this.COMMON_PFX_ALIAS = map.get("COMMON_PFX_ALIAS");
            this.COMMON_PFX_PWD = map.get("COMMON_PFX_PWD");
            this.MAX_OTP_RESEND = map.get("MAX_OTP_RESEND");
            this.MAX_OTP_WRONG_ATTEMPTS = map.get("MAX_OTP_WRONG_ATTEMPTS");
            this.OTP_BLOCK_WINDOW_MINUTES = map.get("OTP_BLOCK_WINDOW_MINUTES");
            this.RICH_COMMUNICATION_SMS_CLIENT_REF = map.get("RICH_COMMUNICATION_SMS_CLIENT_REF");
            this.RICH_COMMUNICATION_SMS_CLIENT_MASK = map.get("RICH_COMMUNICATION_SMS_CLIENT_MASK");
            this.RICH_COMMUNICATION_SMS_CAMPAIGN_NAME = map.get("RICH_COMMUNICATION_SMS_CAMPAIGN_NAME");
            this.GRACE_PERIOD_RENEWAL = map.get("GRACE_PERIOD_RENEWAL");
        } catch (Exception e) {
            CommonUtils.errorStackTrace(currentClassName, e);
        } finally {
            map.clear();
        }
    }

    /**
     * Get grace period for KYC renewal in days
     * @return grace period in days, default 30 if not configured
     */
    public int getGracePeriodDays() {
        try {
            if (this.GRACE_PERIOD_RENEWAL != null && !this.GRACE_PERIOD_RENEWAL.isBlank()) {
                return Integer.parseInt(this.GRACE_PERIOD_RENEWAL);
            }
        } catch (NumberFormatException e) {
            CommonUtils.errorStackTrace(currentClassName, e);
        }
        return 30; // Default 30 days grace period
    }

    /**
     * Check if a KYC expiry date is within the grace period
     * @param expiryDate KYC expiry date
     * @param graceDays Grace period in days
     * @return true if current date is within grace period after expiry
     */
    public static boolean isWithinGracePeriod(java.util.Date expiryDate, int graceDays) {
        if (expiryDate == null) {
            return false;
        }
        java.time.LocalDate expiry = new java.sql.Date(expiryDate.getTime()).toLocalDate();
        java.time.LocalDate graceEnd = expiry.plusDays(graceDays);
        java.time.LocalDate today = java.time.LocalDate.now();

        // Check if today is after expiry but before or on grace period end
        return today.isAfter(expiry) && (today.isBefore(graceEnd) || today.isEqual(graceEnd));
    }

}