package com.kyc.controller.web;

import com.kyc.service.impl.IndexImpl;
import com.kyc.service.impl.OtpTriggerServiceImpl;
import com.kyc.utils.logs.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IndexControllers {

    private static LoggerFactory<?> log = null;

    @Autowired
    public IndexControllers(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @PostMapping("loadIndexPage")
    public ResponseEntity<?> loadIndexPage(@RequestBody String txn, HttpServletRequest httpServletRequest) {
        return IndexImpl.loadIndexPage(txn, httpServletRequest, log);
    }

    @PostMapping("sendSmsOTP")
    public ResponseEntity<?> sendSmsOTP(@RequestBody String json, HttpServletRequest httpServletRequest) {
        return OtpTriggerServiceImpl.sendSmsOTP(json, httpServletRequest, log);
    }

    @PostMapping("sendEmailOTP")
    public ResponseEntity<?> sendEmailOTP(@RequestBody String json, HttpServletRequest httpServletRequest) {
        return OtpTriggerServiceImpl.sendEmailOTP(json, httpServletRequest, log);
    }

    @PostMapping("indexVerifyInfo")
    public ResponseEntity<?> proceedVerificationInfo(@RequestBody String json, HttpServletRequest httpServletRequest) {
        return IndexImpl.proceedVerificationInfo(json, httpServletRequest, log);
    }

}