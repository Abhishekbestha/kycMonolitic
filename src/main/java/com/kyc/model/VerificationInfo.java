package com.kyc.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationInfo {
    private String txn;
    // MOBILE
    private String mobileVerificationProvider;
    private String mobileVerificationTime;
    private String mobileVerificatonStatus;
    private String mobileVerificatonIP;
    @SerializedName("MobileOTP")
    private String mobileOTP;
    private String clientMobileOTP;
    private String mobileOtpDuration;

    // EMAIL
    private String emailVerificationProvider;
    private String emailVerificationTime;
    private String emailVerificatonStatus;
    private String emailVerificatonIP;
    @SerializedName("EmailOTP")
    private String emailOTP;
    private String clientEmailOTP;
    private String emailOtpDuration;

    // FACE
    private String faceMatchProvider;
    private double faceMatchScore;
    private String faceVerificationStatus;
    private String faceVrtificationIP;
    private String faceFileIDFromVideo;
//    private String selfiPathFromVideo;
    private String faceFileID;
//    private String selfiPath;
    private String selfiPathUrl;

    // LIVELINESS
    private String livenessVerificationProvider;
    private double livenessScore;

    // VIDEO
    private String videoVerificatonStatus;
    private String videoVerificatonIP;
    private String videoFileID;
//    private String videoPath;
    private String videoData;
    private String videoUrl;

    // IMAGE
    private String imageVerificationStatus;
    private String imageVerificatonIP;
    private String imageFileID;
    private String imagePath;
    private String imageData;

}
