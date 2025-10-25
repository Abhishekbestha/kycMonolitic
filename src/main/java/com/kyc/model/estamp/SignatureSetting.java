package com.kyc.model.estamp;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SignatureSetting {
    private String modeOfSignature;
    private String modeOfAuthentication;
    private boolean captureSelfie;
    private boolean verifyDemographicData;

    public SignatureSetting(String modeOfSignature, String modeOfAuthentication, boolean captureSelfie, boolean verifyDemographicData) {
        this.modeOfSignature = modeOfSignature;
        this.modeOfAuthentication = modeOfAuthentication;
        this.captureSelfie = captureSelfie;
        this.verifyDemographicData = verifyDemographicData;
    }
}
