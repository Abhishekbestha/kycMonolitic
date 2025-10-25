package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerateTokenReq {
    private Meta meta = new Meta();
    private GenerateTokenReqDto request = new GenerateTokenReqDto();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerateTokenReqDto {
        private String clientCode;
    }
}
