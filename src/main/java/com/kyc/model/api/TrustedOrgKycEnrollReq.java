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
@XmlRootElement(name = "trustedOrgKyc")
@XmlAccessorType(XmlAccessType.FIELD)
public class TrustedOrgKycEnrollReq {

    @XmlAttribute(name = "ver")
    private String ver;

    @XmlAttribute(name = "ts")
    private String ts;

    @XmlAttribute(name = "txn")
    private String txn;

    @XmlAttribute(name = "clientCode")
    private String clientCode;

    @XmlElement(name = "kycInfo")
    private KYCInfo kycInfo;

    @XmlElement(name = "Photo")
    private Photo photo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class KYCInfo {

        @XmlAttribute(name = "accountNumber")
        private String accountNumber;

        @XmlAttribute(name = "bankCode")
        private String bankCode;

        @XmlAttribute(name = "orgName")
        private String orgName;

        @XmlAttribute(name = "name")
        private String name;

        @XmlAttribute(name = "nic")
        private String nic;

        @XmlAttribute(name = "address")
        private String address;

        @XmlAttribute(name = "country")
        private String country;

        @XmlAttribute(name = "dateOfBirth")
        private String dateOfBirth;

        @XmlAttribute(name = "email")
        private String email;

        @XmlAttribute(name = "gender")
        private String gender;

        @XmlAttribute(name = "mobile")
        private String mobile;

        @XmlAttribute(name = "isdCode")
        private String isdCode;

        @XmlAttribute(name = "username")
        private String username;

        @XmlAttribute(name = "postalCode")
        private String postalCode;

        @XmlAttribute(name = "province")
        private String province;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Photo {
        @XmlAttribute(name = "format")
        private String format;

        @XmlValue
        private String photoData;
    }
}
