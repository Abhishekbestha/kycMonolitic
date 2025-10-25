package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InitiateTxnReq {
    private Meta meta = new Meta();
    private InitiateTxnReqDto request = new InitiateTxnReqDto();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InitiateTxnReqDto {
        private Authentication authentication = new Authentication();
        private WorkflowDetails workflowDetails = new WorkflowDetails();
        private PersonalDetails personalDetails = new PersonalDetails();
        private BrandingDetails brandingDetails = new BrandingDetails();
        private Urls urls = new Urls();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Authentication {
        private String clientCode = "";
        private String token = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkflowDetails {
        private String workflowid = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalDetails {
        private MobileNumber mobileNumber = new MobileNumber();
        private emailID emailID = new emailID();
        private Username username = new Username();
        private OrgDetails orgDetails = new OrgDetails();

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class MobileNumber {
            private String isdCode = "";
            private String value = "";
            private boolean isVerificationRequired = true;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class emailID {
            private String value = "";
            private boolean isVerificationRequired = true;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class OrgDetails {
            private String name = "";
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Username {
            private String value = "";
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BrandingDetails {
        private String leftLogoTemplateID = "";
        private String rightLogoTemplateID = "";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Urls {
        private String redirectionURL = "";
        private String callBackURL = "";
    }

}
