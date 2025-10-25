package com.kyc.model.estamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EStampingOfflineResponse {
    private boolean IsSuccess;
    private List<String> Messages;
    private int ErrorCode;
    private OfflineResponse Response;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OfflineResponse{
        private String ReferenceNo;
        private List<Object> DocumentNumberList;
        private List<Object> DocumentIdList;
        private boolean Status;
        private int WorkflowId;
        private String URL;
        private String ParallelSigningURLs;
        private String TransactionNumber;
        private String RedirectURL;
        private String ResponseCode;
    }
}
