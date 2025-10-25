package com.kyc.model.estamp;

public class AuthorizeAppRequest {

    private String AppName;
    private String SecretKey;

    public String getAppName() {
        return AppName;
    }

    public void setAppName(String AppName) {
        this.AppName = AppName;
    }

    public String getSecretKey() {
        return SecretKey;
    }

    public void setSecretKey(String SecretKey) {
        this.SecretKey = SecretKey;
    }
}
