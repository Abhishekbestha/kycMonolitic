package com.kyc.model.telcomm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommEmailDetails {
    private String emailBody;
    private String toEmailId;
    private String emailSubject;
    private String ccAddress;
    private String bccAddress;
    private String fromName;
    private String fromEmailId;
    private String replyTo;
    private String commServerEmailAuthKey;
    private String commServerEmailFromID;
    private String commServerSendEmailMIME_URL;
    private String commServerSendEmailMIME_URLv2;
    private String commServerEmailAppCode;
    private int commServerEmailApplicationID;
    private String commServerEmailRequestVer;
    private String commServerSendEmailURL;
    private String otp;
}
