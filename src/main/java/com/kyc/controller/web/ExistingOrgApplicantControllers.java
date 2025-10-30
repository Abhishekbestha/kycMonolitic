package com.kyc.controller.web;

import com.kyc.service.impl.ExistingOrgApplicantImpl;
import com.kyc.utils.logs.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/web")
public class ExistingOrgApplicantControllers {
    private static LoggerFactory<?> log = null;

    @Autowired
    public ExistingOrgApplicantControllers(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @RequestMapping(value = "existingApplicantInfoProceed", method = {RequestMethod.POST})
    public ResponseEntity<?> existingApplicantInfoProceed(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return ExistingOrgApplicantImpl.existingApplicantInfoProceed(txn, json, httpServletRequest, log);
    }

    @RequestMapping(value = "existingApplicantDocsUpload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> existingApplicantDocsUpload(@RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                         @RequestParam("fileDetails") List<String> fileDetails,
                                                         @RequestParam("documentType") String documentType,
                                                         @RequestParam("identityNumber") String identityNumber,
                                                         @RequestParam("expiryDate") String expiryDate,
                                                         @RequestAttribute("Authorization") String txn,
                                                         HttpServletRequest httpServletRequest) {
        return ExistingOrgApplicantImpl.existingApplicantDocsUpload(txn, files, fileDetails, documentType,
                identityNumber, expiryDate, httpServletRequest,
                log);
    }

    @PostMapping("existingApplicantVideoRecording")
    public ResponseEntity<?> existingApplicantVideoRecording(@RequestAttribute("Authorization") String txn, @RequestBody Map<String, String> json, HttpServletRequest httpServletRequest) {
        return ExistingOrgApplicantImpl.existingApplicantVideoRecording(txn, json, httpServletRequest, log);
    }

    @PostMapping("generatePinForOrgApplicant")
    public ResponseEntity<?> generatePinForOrgApplicant(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return ExistingOrgApplicantImpl.generatePinForOrgApplicant(txn, json, httpServletRequest, log);
    }

    @GetMapping("loadConsentPdfForOrgApplicant")
    @ResponseBody
    public ResponseEntity<?> getConsentPdf(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return ExistingOrgApplicantImpl.getConsentPdfForExistingOrgApplicant(txn, httpServletRequest);
    }

    @RequestMapping(value = "submitConsentPageForOrgApplicant", method = {RequestMethod.POST})
    public ResponseEntity<?> submitConsentPageForInd(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return ExistingOrgApplicantImpl.submitConsentPageForExistingOrgApplicant(txn, httpServletRequest, log);
    }

}
