package com.kyc.model.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.xml.bind.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@XmlRootElement(name = "trustedOrgKycResp")
@XmlAccessorType(XmlAccessType.FIELD)
public class TrustedOrgKycEnrollResp {

    @XmlAttribute(name = "txn")
    private String txn;

    @XmlAttribute(name = "ts")
    private String ts;

    @XmlAttribute(name = "ver")
    private String ver;

    @XmlAttribute(name = "status")
    private String status;

    @XmlAttribute(name = "errorCode")
    private String errorCode;

    @XmlAttribute(name = "errorMessage")
    private String errorMessage;

    @XmlElement(name = "enrollmentInfo")
    private EnrollmentInfo enrollmentInfo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class EnrollmentInfo {

        @XmlAttribute(name = "applicationNo")
        private String applicationNo;

        @XmlAttribute(name = "username")
        private String username;

        @XmlAttribute(name = "kycStatus")
        private String kycStatus;

        @XmlAttribute(name = "message")
        private String message;

    }
}
