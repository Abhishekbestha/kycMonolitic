package com.kyc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnrolmentInfoResponse {
    private int errorCode;
    private String errorMessage;
    private int status;
    private int kycID;
}
