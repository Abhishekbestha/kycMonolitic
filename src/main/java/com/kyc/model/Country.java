package com.kyc.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.sql.Timestamp;

/**
 * Country model representing mas_countries table
 * Used for populating country dropdown in KYC forms
 * Country code follows ISO 3166-1 alpha-2 standard for CSR generation
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Country {

    private Integer countryId;
    private String countryName;
    private String countryCode;  // ISO 3166-1 alpha-2 code (e.g., "LK" for Sri Lanka)
    private Integer isActive;
    private Timestamp createdDate;
    private Timestamp updatedDate;

    public Country() {
    }

    public Country(Integer countryId, String countryName) {
        this.countryId = countryId;
        this.countryName = countryName;
        this.isActive = 1;
    }

    public Country(Integer countryId, String countryName, String countryCode) {
        this.countryId = countryId;
        this.countryName = countryName;
        this.countryCode = countryCode;
        this.isActive = 1;
    }

    public Country(Integer countryId, String countryName, String countryCode, Integer isActive) {
        this.countryId = countryId;
        this.countryName = countryName;
        this.countryCode = countryCode;
        this.isActive = isActive;
    }

    // Getters and Setters

    public Integer getCountryId() {
        return countryId;
    }

    public void setCountryId(Integer countryId) {
        this.countryId = countryId;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public Timestamp getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Timestamp createdDate) {
        this.createdDate = createdDate;
    }

    public Timestamp getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Timestamp updatedDate) {
        this.updatedDate = updatedDate;
    }

    @Override
    public String toString() {
        return "Country{" +
                "countryId=" + countryId +
                ", countryName='" + countryName + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", isActive=" + isActive +
                ", createdDate=" + createdDate +
                ", updatedDate=" + updatedDate +
                '}';
    }
}
