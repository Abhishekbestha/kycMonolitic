package com.kyc.model.kyc;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalJson {
    @SerializedName("UserDetails")
    public UserDetails userDetails = new UserDetails();
    @SerializedName("VerificationDetails")
    public VerificationDetails verificationDetails = new VerificationDetails();
    @SerializedName("FileDetails")
    public List<FileDetails> fileDetails = new ArrayList<>();
    @SerializedName("AdditionalData")
    public AdditionalData additionalData = new AdditionalData();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserDetails {
        @SerializedName("FirstName")
        private String firstName = "";
        @SerializedName("LastName")
        private String lastName = "";
        @SerializedName("Email")
        private String email = "";
        @SerializedName("Mobile")
        private String mobile = "";
        @SerializedName("DOB")
        private String dob = "";
        @SerializedName("Gender")
        private String gender = "";
        @SerializedName("AddressLine1")
        private String addressLine1 = "";
        @SerializedName("AddressLine2")
        private String addressLine2 = "";
        @SerializedName("City")
        private String city = "";
        @SerializedName("State")
        private String state = "";
        @SerializedName("Province")
        private String province = "";
        @SerializedName("Country")
        private String country = "";
        @SerializedName("PostalCode")
        private String postalCode = "";
        @SerializedName("Photo")
        private String photo = "";

        @SerializedName("PlaceOfBirth")
        private String placeOfBirth = "";
        @SerializedName("OrganizationUnit")
        private String organizationUnit = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerificationDetails {
        @SerializedName("Liveness")
        private List<Details> liveness = new ArrayList<>();
        @SerializedName("FaceMatch")
        private List<Details> faceMatch = new ArrayList<>();
        @SerializedName("Document")
        private List<Details> document = new ArrayList<>();

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Details {
            @SerializedName("Type")
            private String type = "";
            @SerializedName("Provider")
            private String provider = "";
            @SerializedName("Score")
            private double score;
            @SerializedName("Status")
            private int status;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileDetails {
        @SerializedName("Name")
        private String name = "";
        @SerializedName("ID")
        private String id = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdditionalData {
        @SerializedName("FacePhoto")
        private String facePhoto = "";
        @SerializedName("KycSource")
        private String kycSource = "";
    }

}
