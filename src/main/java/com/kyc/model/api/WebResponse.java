package com.kyc.model.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class WebResponse {
    private boolean status = false;
    private String errorCode;
    private String message;
    private Details details = new Details();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class Details {
        private RedirectionDetails redirectionDetails = new RedirectionDetails();
        private Map<String ,Object> additionalDetails;
        private Map<String ,Object> stepDetails;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        public static class RedirectionDetails {
            private String nextPage;
            private String prevStep;
            private String editPage;
        }
    }
}
