package com.kyc.model.telcomm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommResponse {
    private String status;
    private String errorMessage;
    private String errorCode;
    private String responseTs;
    private String requestTxn;
}
