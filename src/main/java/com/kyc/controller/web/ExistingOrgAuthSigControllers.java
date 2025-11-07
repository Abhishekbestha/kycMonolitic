package com.kyc.controller.web;

import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.service.impl.ExistingOrgAuthImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/web")
public class ExistingOrgAuthSigControllers {

    private static final Logger<Class<?>> log = new LoggerFactory<>(ExistingOrgAuthSigControllers.class);

    @RequestMapping(value = "existingProceedAuthSigInfo", method = {RequestMethod.POST})
    public ResponseEntity<?> existingProceedAuthSigInfo(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return ExistingOrgAuthImpl.existingProceedAuthSigInfo(txn, json, httpServletRequest, log);
    }

    @PostMapping("existingSubmitAuthSigProof")
    public ResponseEntity<?> existingSubmitAuthSigDoc(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest, @RequestParam Map<String, MultipartFile> files) {
        return ExistingOrgAuthImpl.existingAuthSigProofDoc(txn, httpServletRequest, files, log);
    }

    @PostMapping("existingSubmitAuthSigProofs")
    public ResponseEntity<?> existingSubmitAuthSigProofs(@RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                         @RequestParam("fileDetails") List<String> fileDetails,
                                                         @RequestParam("documentType") String documentType,
                                                         @RequestParam("identityNumber") String identityNumber,
                                                         @RequestParam("expiryDate") String expiryDate,
                                                         @RequestAttribute("Authorization") String txn,
                                                         HttpServletRequest httpServletRequest) {
        return ExistingOrgAuthImpl.existingSubmitAuthSigProofs(txn, files, fileDetails, documentType,
                identityNumber, expiryDate, httpServletRequest,
                log);
    }

    @PostMapping("existingVideoRecordingForOrgAuth")
    public ResponseEntity<?> existingVideoRecordingForOrgAuth(@RequestAttribute("Authorization") String txn, @RequestBody Map<String, String> json, HttpServletRequest httpServletRequest) {
        return ExistingOrgAuthImpl.existingOrgForAuthVideoRecording(txn, json, httpServletRequest, log);
    }

    @PostMapping("generatePinForAdditionalAuthSig")
    public ResponseEntity<?> generatePinForAdditionalAuthSig(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return ExistingOrgAuthImpl.generatePinForAdditionalAuthSig(txn, json, httpServletRequest, log);
    }

    @GetMapping("loadConsentPdfForExistingOrgAuth")
    public ResponseEntity<?> getConsentPdf(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return ExistingOrgAuthImpl.getConsentPdfForExistingOrgAuth(txn, httpServletRequest);
    }

    @RequestMapping(value = "submitConsentPageForExistingOrgAuth", method = {RequestMethod.POST})
    public ResponseEntity<?> submitConsentPageForInd(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return ExistingOrgAuthImpl.submitConsentPageForExistingOrgAuth(txn, httpServletRequest, log);
    }

}
