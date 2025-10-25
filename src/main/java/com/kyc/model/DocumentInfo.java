package com.kyc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentInfo {
    private String proofOfIdentityBase64;
    private int proofOfIdentityFiletype;
    private String proofOfIdentityFileUrl;

    private String proofOfAddressBase64;
    private int proofOfAddressFiletype;
    private String proofOfAddressFileUrl;

    private String proofOfEmployeeCardBase64;
    private int proofOfEmployeeCardFiletype;
    private String proofOfEmployeeCardFileUrl;

    private String proofOfPhotoIdCardBase64;
    private int proofOfPhotoIdCardFiletype;
    private String proofOfPhotoIdCardFileUrl;

    private String docUploadStatus;
    private String docVerificationMethod;
    private String docVerificationProvider;
    private double docVerificationScore;

}
