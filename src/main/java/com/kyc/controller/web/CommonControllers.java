package com.kyc.controller.web;

import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.service.impl.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class CommonControllers {

    private static final Logger<Class<?>> log = new LoggerFactory<>(CommonControllers.class);

    @RequestMapping(value = "web/getLogos", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> getLogos(@RequestAttribute("Authorization") String txn) {
        return LogoServiceImpl.getLogos(txn, log);
    }

    @RequestMapping(value = "documentDownload", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> documentDownload(@RequestParam("x") String token, HttpServletRequest httpServletRequest) {
        return DocumentDownloadServiceImpl.documentDownload(token, httpServletRequest, log);
    }

    @RequestMapping(value = "email-verify", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> emailVerifyViaMail(@RequestParam(value = "x") String x, HttpServletRequest httpServletRequest) {
        return OtpTriggerServiceImpl.handleEmailVerifyViaMail(x, httpServletRequest, log);
    }

    @RequestMapping(value = "web/successInit", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> handleSuccessInit(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) throws Exception {
        return SuccessServiceImpl.handleSuccessInit(txn, httpServletRequest, log);
    }

    @PostMapping("web/selfiCaptureProceed")
    public ResponseEntity<?> captureSelfie(@RequestAttribute("Authorization") String txn, @RequestParam("ImgBase64") String imgBase64, HttpServletRequest httpServletRequest) {
        return SelfieCaptureServiceImpl.captureSelfie(txn, imgBase64, httpServletRequest, log);
    }

    @PostMapping("web/loadUserData")
    public ResponseEntity<?> loadUserData(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return CommonImpl.loadUserData(txn, httpServletRequest, log);
    }

    @PostMapping("web/checkEmail")
    public ResponseEntity<?> checkEmail(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return CommonImpl.checkEmail(txn, httpServletRequest, log);
    }

    @PostMapping("web/updateEmail")
    public ResponseEntity<?> updateEmail(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return CommonImpl.updateEmail(txn, json, httpServletRequest, log);
    }

    @PostMapping("web/refreshSession")
    public ResponseEntity<?> refreshSession(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return CommonImpl.refreshSession(txn, httpServletRequest, log);
    }

    @PostMapping("web/logoutSession")
    public ResponseEntity<?> logout(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return CommonImpl.logout(txn, httpServletRequest, log);
    }

    @PostMapping("web/fetchTxnDetails")
    public ResponseEntity<?> fetchTxnDetails(@RequestAttribute("Authorization") String txn) {
        return CommonImpl.fetchTxnDetails(txn, log);
    }

    @PostMapping("web/getImageBytes")
    public ResponseEntity<?> getImageBytes(@RequestHeader("Authorization") String authorization, @RequestParam("x") String x) {
        return DocumentDownloadServiceImpl.getImageBytes(authorization, x);
    }

}