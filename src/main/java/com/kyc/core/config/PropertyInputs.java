package com.kyc.core.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

@Component
@Data
@Configuration
@Order(1)  // First: Load properties from kyc.properties file
public class PropertyInputs {

    private String MYSQL_DB_HOST;
    private String MYSQL_DB_PORT;
    private String MYSQL_DB_NAME;
    private String MYSQL_DB_SCHEMA_KYC;
    private String MYSQL_DB_SCHEMA_DIGITAL;
    private String MYSQL_DB_USERNAME;
    private String MYSQL_DB_PASSWORD;
    private String MYSQL_DB_IDLE_TIME;
    private String MYSQL_DB_MAX_POOL_SIZE;
    private String LOGS_PATH;
    private String DEMO_URL;

    public PropertyInputs() {
//        System.out.println("PropertyInputs bean is being created");
    }

    public static String getEnvironmentVariable() {
        String envVariable = System.getProperty("LANKAPAY_KYC") != null ? System.getProperty("LANKAPAY_KYC") : "";
        if (envVariable == null || envVariable.isEmpty()) {
            envVariable = System.getenv("LANKAPAY_KYC") != null ? System.getenv("LANKAPAY_KYC") : "";
        }
        return envVariable;
    }

    @PostConstruct
    public void loadProperties() {
        try {
            String projectPropertyFolder = getEnvironmentVariable();
            System.out.println("projectPropertyFolder: " + projectPropertyFolder);
            Properties properties = new Properties();
            try (InputStream in = new FileInputStream(projectPropertyFolder + File.separator + "kyc.properties")) {
                properties.load(in);
            }
            this.LOGS_PATH = properties.getProperty("LOGS_PATH");
            this.MYSQL_DB_HOST = properties.getProperty("MYSQL_DB_HOST").trim();
            this.MYSQL_DB_PORT = properties.getProperty("MYSQL_DB_PORT").trim();
            this.MYSQL_DB_NAME = properties.getProperty("MYSQL_DB_NAME").trim();
            this.MYSQL_DB_USERNAME = properties.getProperty("MYSQL_DB_USERNAME").trim();
            this.MYSQL_DB_PASSWORD = properties.getProperty("MYSQL_DB_PASSWORD").trim();
            this.MYSQL_DB_IDLE_TIME = properties.getProperty("MYSQL_DB_IDLE_TIME").trim();
            this.MYSQL_DB_MAX_POOL_SIZE = properties.getProperty("MYSQL_DB_MAX_POOL_SIZE").trim();
            this.MYSQL_DB_SCHEMA_KYC = properties.getProperty("MYSQL_DB_SCHEMA_KYC").trim();
            this.MYSQL_DB_SCHEMA_DIGITAL = properties.getProperty("MYSQL_DB_SCHEMA_DIGITAL").trim();
            this.DEMO_URL = properties.getProperty("DEMO_URL");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}
