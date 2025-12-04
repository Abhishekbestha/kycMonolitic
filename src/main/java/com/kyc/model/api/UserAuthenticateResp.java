package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthenticateResp {
    private String transactionNumber;
    private boolean status;
    private String message;
}
