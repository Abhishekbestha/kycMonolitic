package com.kyc.controller.web;

import com.kyc.service.impl.IndividualImpl;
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
public class IndividualApplicantControllers {

    private static LoggerFactory<?> log = null;

    @Autowired
    public IndividualApplicantControllers(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @RequestMapping(value = "proceedApplicantInfo", method = {RequestMethod.POST})
    public ResponseEntity<?> proceedApplicantInfo(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return IndividualImpl.proceedApplicantInfo(txn, json, httpServletRequest, log);
    }

    @RequestMapping(value = "uploadApplicantDocs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadApplicantDocs(@RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                         @RequestParam("fileDetails") List<String> fileDetails,
                                                         @RequestParam("documentType") String documentType,
                                                         @RequestParam("identityNumber") String identityNumber,
                                                         @RequestParam("expiryDate") String expiryDate,
                                                         @RequestAttribute("Authorization") String txn,
                                                         HttpServletRequest httpServletRequest) {
        return IndividualImpl.uploadApplicantDocs(txn, files, fileDetails, documentType,
                identityNumber, expiryDate, httpServletRequest,
                log);
    }

    @PostMapping("proceedVideoRecordingForInd")
    public ResponseEntity<?> proceedVideoRecordingForInd(@RequestAttribute("Authorization") String txn, @RequestBody Map<String, String> json, HttpServletRequest httpServletRequest) {
        return IndividualImpl.proceedVideoRecordingForInd(txn, json, httpServletRequest, log);
    }

    @PostMapping("generatePinForInd")
    public ResponseEntity<?> generatePinForInd(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return IndividualImpl.generatePinForInd(txn, json, httpServletRequest, log);
    }

    @GetMapping("loadConsentPdfForInd")
    @ResponseBody
    public ResponseEntity<?> getConsentPdf(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return IndividualImpl.getConsentPdfForInd(txn, httpServletRequest);
    }

    @RequestMapping(value = "submitConsentPageForInd", method = {RequestMethod.POST})
    public ResponseEntity<?> submitConsentPageForInd(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return IndividualImpl.submitConsentPageForInd(txn, httpServletRequest, log);
    }

}