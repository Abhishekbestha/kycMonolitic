package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FetchKycDetailsResp {
    private String transactionNumber;
    private boolean status;
    private String errorMessage;
    private Object details;
}
