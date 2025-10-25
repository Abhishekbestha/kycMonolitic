package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FetchKycDetailsReq {
    private Meta meta = new Meta();
    private AuthenticationDto authentication = new AuthenticationDto();
    private KycDataDto kycData = new KycDataDto();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthenticationDto {
        private String token;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KycDataDto {
        private String username;
        private String pin;
    }
}
