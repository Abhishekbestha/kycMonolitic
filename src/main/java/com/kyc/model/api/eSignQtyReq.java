package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class eSignQtyReq {
    private Meta meta = new Meta();
    private Request request = new Request();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private String username;
    }
}
