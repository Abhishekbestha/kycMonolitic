package com.kyc.model.estamp;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class EStampingFetchResponse {
    private boolean IsSuccess;
    private List<String> Messages;
    private int ErrorCode;
    private String Response;
}
