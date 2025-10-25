package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InitTxnResponse {
    private boolean status;
    private String errorCode;
    private String errorMessage;
    private String txnref;
}
