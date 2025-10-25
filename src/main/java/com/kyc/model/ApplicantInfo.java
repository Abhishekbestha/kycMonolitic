package com.kyc.model;

import com.google.gson.annotations.SerializedName;
import com.kyc.utils.enums.Verification;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplicantInfo {
    private String kycInfo;
    private String firstName;
    private String lastName;
    @SerializedName("NationalID")
    private String nationalID;
    @SerializedName("SerialNumber")
    private String serialNumber;
    @SerializedName("MobileNo")
    private String mobileNo;
    @SerializedName("EmailID")
    private String emailID;
    @SerializedName("Gender")
    private String gender;
    @SerializedName("DOB")
    private String dob;
    @SerializedName("AddressLine1")
    private String addressLine1;
    @SerializedName("AddressLine2")
    private String addressLine2;
    @SerializedName("City")
    private String city;
    @SerializedName("State")
    private String state;
    @SerializedName("Country")
    private String country;
    private String province;
    private String ipAddress;
    private String photoBase64;
    private Verification verification;
    private String pincode;
    private String aadhaarReference;
    private String applicantPAN;
    private String kycMode;
    private String countryID;
    @SerializedName("idcode")
    private String idCode;
    private String digilockerid;
    private String ktpNumber;
    private String placeOfBirth;
    private String organizationUnit;
    private String position;
    private String IsdCode;
    private String aadharMobileHash;
    private String aadharEmailHash;
}
