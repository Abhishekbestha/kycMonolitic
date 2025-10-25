package com.kyc.controller.web;

import com.kyc.service.impl.UserCredentialsImpl;
import com.kyc.utils.logs.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserCredentialsControllers {

    private static LoggerFactory<?> log = null;

    @Autowired
    public UserCredentialsControllers(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }


    @PostMapping("web/loadUserDataForPin")
    public ResponseEntity<?> loadUserDataForPin(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return UserCredentialsImpl.loadUserDataForPin(txn, httpServletRequest, log);
    }

    @PostMapping("web/updateUserPin")
    public ResponseEntity<?> updateUserPin(@RequestBody String jsonRequest, @RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return UserCredentialsImpl.updateUserPin(jsonRequest, txn, httpServletRequest, log);
    }
}
