package com.kyc.model.kyc;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InternalJson {

    @SerializedName("KycDetails")
    public KycDetails kycDetails = new KycDetails();
    @SerializedName("FileDetails")
    public List<FileObject> fileDetails = new ArrayList<>();
    @SerializedName("VerificationDetails")
    public VerificationDetails verificationDetails = new VerificationDetails();
    @SerializedName("AdditionalData")
    public AdditionalData additionalData = new AdditionalData();

    public void addFileDetail(FileObject fileObject) {
        this.fileDetails.add(fileObject);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FileObject {
        @SerializedName("Type")
        private String type = "";
        @SerializedName("Identifier")
        private String identifier = "";
        @SerializedName("IdentifierData")
        private String identifierData = "";
        @SerializedName("IdentifierExpDate")
        private String identifierExpDate = "";
        @SerializedName("DisplayName")
        private String displayName = "";
        @SerializedName("StorageType")
        private String storageType = "";
        @SerializedName("Value")
        private String value = "";
        @SerializedName("IsActiveStatus")
        private String isActiveStatus = "";
        @SerializedName("CreatedDate")
        private String createdDate = "";
        @SerializedName("ExpiryDate")
        private String expiryDate = "";
        @SerializedName("FrontID")
        private String frontID = "";
        @SerializedName("BackID")
        private String backID = "";

        @SerializedName("DiscrepancyReason")
        private String discrepancyReason = "";
        @SerializedName("DiscrepancyTime")
        private String discrepancyTime = "";
        @SerializedName("RollbackReason")
        private String rollbackReason = "";
        @SerializedName("ApprovalTime")
        private String approvalTime = "";
        @SerializedName("ReviewedBy")
        private String reviewedBy = "";
        @SerializedName("VideoCode")
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        private String videoCode = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerificationDetails {
        @SerializedName("Liveness")
        public List<CommonVerifyDetails> liveness = new ArrayList<>();
        @SerializedName("FaceMatch")
        public List<CommonVerifyDetails> faceMatch = new ArrayList<>();
        @SerializedName("Document")
        public CommonVerifyDetails document = new CommonVerifyDetails();
        @SerializedName("Email")
        public CommonVerifyDetails email = new CommonVerifyDetails();
        @SerializedName("Mobile")
        public CommonVerifyDetails mobile = new CommonVerifyDetails();
        @SerializedName("Video")
        public CommonVerifyDetails video = new CommonVerifyDetails();

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CommonVerifyDetails {
            @SerializedName("Type")
            private String type;
            @SerializedName("Provider")
            private String provider;
            @SerializedName("Score")
            private Double score;
            @SerializedName("Status")
            private int status;
            @SerializedName("DurationTime")
            private String durationTime;
            @SerializedName("ValidatedTime")
            private String validatedTime;
            @SerializedName("Value")
            private String value;
            @SerializedName("IpAddress")
            private String ipAddress;
            @SerializedName("VideoCode")
            private String videoCode;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdditionalData {
        @SerializedName("KycSource")
        private String kycSource = "";
        @SerializedName("Username")
        private String username = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KycDetails {
        @SerializedName("IndividualApplicantDetails")
        public IndividualApplicantDetails individualApplicantDetails = new IndividualApplicantDetails();
        @SerializedName("OrganizationDetails")
        public OrganizationDetails organizationDetails = new OrganizationDetails();
        @SerializedName("OrganizationAuthSignatoryDetails")
        public OrganizationAuthSignatoryDetails organizationAuthSignatoryDetails = new OrganizationAuthSignatoryDetails();
        @SerializedName("OrganizationApplicantDetails")
        public OrganizationApplicantDetails organizationApplicantDetails = new OrganizationApplicantDetails();

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class IndividualApplicantDetails {
            @SerializedName("Name")
            private String name;
            @SerializedName("NIC")
            private String nic;
            @SerializedName("EmpID")
            private String empId;
            @SerializedName("Gender")
            private String gender = "";
            @SerializedName("DateOfBirth")
            private String dateOfBirth = "";
            @SerializedName("AddressLine1")
            private String addressLine1 = "";
            @SerializedName("AddressLine2")
            private String addressLine2 = "";
            @SerializedName("Country")
            private String country = "";
            @SerializedName("CountryCode")
            private String countryCode = "";
            @SerializedName("Province")
            private String province = "";
            @SerializedName("City")
            private String city = "";
            @SerializedName("PostalCode")
            private String postalCode = "";
            @SerializedName("ConsentPdf")
            private String consentPdf = "";
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class OrganizationDetails {
            @SerializedName("OrgName")
            private String orgName;
            @SerializedName("NIC")
            private String nic;
            @SerializedName("TIN")
            private String tin;
            @SerializedName("VAT")
            private String vat;
            @SerializedName("OrgType")
            private String orgType;
            @SerializedName("OrgRegNo")
            private String orgRegNo;
            @SerializedName("AddressLine1")
            private String addressLine1 = "";
            @SerializedName("AddressLine2")
            private String addressLine2 = "";
            @SerializedName("Country")
            private String country = "";
            @SerializedName("CountryCode")
            private String countryCode = "";
            @SerializedName("Province")
            private String province = "";
            @SerializedName("City")
            private String city = "";
            @SerializedName("PostalCode")
            private String postalCode = "";
            @SerializedName("AdditionalDetails")
            private List<?> additionalDetails;
            @SerializedName("ConsentPdf")
            private String consentPdf = "";
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class OrganizationAuthSignatoryDetails {
            @SerializedName("Name")
            private String name;
            @SerializedName("NIC")
            private String nic;
            @SerializedName("EmpID")
            private String empId;
            @SerializedName("EmpDesignation")
            private String empDesignation;
            @SerializedName("Gender")
            private String gender = "";
            @SerializedName("DateOfBirth")
            private String dateOfBirth = "";
            @SerializedName("AddressLine1")
            private String addressLine1 = "";
            @SerializedName("AddressLine2")
            private String addressLine2 = "";
            @SerializedName("Country")
            private String country = "";
            @SerializedName("CountryCode")
            private String countryCode = "";
            @SerializedName("Province")
            private String province = "";
            @SerializedName("City")
            private String city = "";
            @SerializedName("PostalCode")
            private String postalCode = "";
            @SerializedName("ConsentPdf")
            private String consentPdf = "";
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class OrganizationApplicantDetails {
            @SerializedName("Name")
            private String name;
            @SerializedName("NIC")
            private String nic;
            @SerializedName("EmpID")
            private String empId;
            @SerializedName("Gender")
            private String gender = "";
            @SerializedName("DateOfBirth")
            private String dateOfBirth = "";
            @SerializedName("bankCode")
            private String bankCode = "";
            @SerializedName("accountNumber")
            private String accountNumber = "";
            @SerializedName("AddressLine1")
            private String addressLine1 = "";
            @SerializedName("AddressLine2")
            private String addressLine2 = "";
            @SerializedName("Country")
            private String country = "";
            @SerializedName("CountryCode")
            private String countryCode = "";
            @SerializedName("Province")
            private String province = "";
            @SerializedName("City")
            private String city = "";
            @SerializedName("PostalCode")
            private String postalCode = "";
            @SerializedName("ConsentPdf")
            private String consentPdf = "";
        }

    }

}
