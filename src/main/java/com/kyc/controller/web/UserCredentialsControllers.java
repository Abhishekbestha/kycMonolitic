package com.kyc.controller.web;

import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.service.impl.UserCredentialsImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserCredentialsControllers {

    private static final Logger<Class<?>> log = new LoggerFactory<>(UserCredentialsControllers.class);


    @PostMapping("web/loadUserDataForPin")
    public ResponseEntity<?> loadUserDataForPin(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return UserCredentialsImpl.loadUserDataForPin(txn, httpServletRequest, log);
    }

    @PostMapping("web/updateUserPin")
    public ResponseEntity<?> updateUserPin(@RequestBody String jsonRequest, @RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return UserCredentialsImpl.updateUserPin(jsonRequest, txn, httpServletRequest, log);
    }
}
