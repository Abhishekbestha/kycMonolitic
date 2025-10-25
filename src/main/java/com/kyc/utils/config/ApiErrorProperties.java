package com.kyc.utils.config;

import lombok.Data;

import java.io.InputStream;
import java.util.Properties;

@Data
public class ApiErrorProperties extends Throwable {
    private static Properties pr;
    private String errorCode;
    private String errorMessage;

    private ApiErrorProperties() {
        try {
            InputStream fis = this.getClass().getClassLoader().getResourceAsStream("ApiErrors.properties");
            pr = new Properties();
            pr.load(fis);
            fis.close();
        } catch (Exception ex) {
            System.out.println("setup error");
            ex.printStackTrace(System.out);
        }
    }

    public ApiErrorProperties(String errorCode) {
        if (pr == null) {
            new ApiErrorProperties();
        }
        this.errorMessage = pr.getProperty(errorCode);
        this.errorCode = (errorCode);
    }

    public ApiErrorProperties(String errorCode, String errorMessage) {
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
    }
}
