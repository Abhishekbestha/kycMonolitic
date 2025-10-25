package com.kyc.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.SimpleDateFormat;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Meta {
    private String ver = "1.0";
    private String ts;
    private String txn;
    private String hash;
    private String status;
    private String errorCode;
    private String errorMessage;

    public Meta(String txn, String errorCode, String errorMessage) {
        this.txn = txn;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.status = "0";
        this.ts = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
    }

    public Meta(String txn) {
        this.txn = txn;
        this.errorCode = "";
        this.errorMessage = "";
        this.status = "1";
        this.ts = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
    }

    public Meta(String txn, String errorMessage) {
        this.txn = txn;
        this.errorCode = "";
        this.errorMessage = errorMessage;
        this.status = "1";
        this.ts = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
    }

}
