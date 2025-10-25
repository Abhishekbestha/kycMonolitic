package com.kyc.model.telcomm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommSmsDetails {
    private String mobileNumber;
    private String isdCode;
    private boolean isForeignNumber;
    private String message;
    private String templateID;
    private String purpose;
    private String commServerSmsAppCode;
    private String commServerSmsAuthKey;
    private String commServerSmsRequestVer;
    private String commServerSmsApplicationID;
    private String commServerSmsAccountID;
    private String commServerSmsAccountIDForeign;
    private String commServerSendSmsURL;
}
