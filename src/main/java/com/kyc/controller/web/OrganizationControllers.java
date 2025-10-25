package com.kyc.controller.web;

import com.kyc.service.impl.IndividualImpl;
import com.kyc.service.impl.OrgEnrollImpl;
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
public class OrganizationControllers {

    private static LoggerFactory<?> log = null;

    @Autowired
    public OrganizationControllers(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @PostMapping("loadOrgEnroll")
    public ResponseEntity<?> loadOrgEnroll(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.loadOrgEnroll(txn, httpServletRequest, log);
    }

    @PostMapping("proceedOrgEnroll")
    public ResponseEntity<?> proceedOrgEnroll(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.proceedOrgEnroll(txn, json, httpServletRequest, log);
    }

    @PostMapping("loadOrgTypes")
    public ResponseEntity<?> loadOrgTypes(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.loadOrgTypes(txn, httpServletRequest, log);
    }

    @PostMapping("saveOrgType")
    public ResponseEntity<?> saveOrgType(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.saveOrgType(txn, json, httpServletRequest, log);
    }

    @PostMapping("loadOrgDocTypes")
    public ResponseEntity<?> loadOrgDocTypes(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.loadOrgDocTypes(txn, httpServletRequest, log);
    }

    @PostMapping("uploadOrgDocs")
    public ResponseEntity<?> uploadOrgDocs(@RequestAttribute("Authorization") String txn,
            HttpServletRequest httpServletRequest,
            @RequestParam(required = false) Map<String, String> textFields,
            @RequestParam(required = false) Map<String, MultipartFile> uploadFields
    ) {
        return OrgEnrollImpl.uploadOrgDocs(txn, httpServletRequest, textFields, uploadFields, log);
    }


    @PostMapping("loadOrgMandateDoc")
    public ResponseEntity<?> loadOrgMandateDoc(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.loadOrgMandateDoc(txn, httpServletRequest, log);
    }

    @PostMapping("submitOrgMandateDoc")
    public ResponseEntity<?> submitOrgMandateDoc(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest, @RequestParam Map<String, MultipartFile> files) {
        return OrgEnrollImpl.submitOrgMandateDoc(txn, httpServletRequest, files, log);
    }

    @PostMapping("loadOrgTermsConditionsDoc")
    public ResponseEntity<?> loadOrgTermsConditionsDoc(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.loadOrgTermsConditionsDoc(txn, httpServletRequest, log);
    }

    @PostMapping("submitOrgTermsConditionsDoc")
    public ResponseEntity<?> submitOrgTermsConditionsDoc(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest, @RequestParam Map<String, MultipartFile> files) {
        return OrgEnrollImpl.submitOrgTermsConditionsDoc(txn, httpServletRequest, files, log);
    }

    @RequestMapping(value = "proceedAuthSigInfo", method = {RequestMethod.POST})
    public ResponseEntity<?> proceedAuthSigInfo(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.proceedAuthSigInfo(txn, json, httpServletRequest, log);
    }

    @RequestMapping(value = "uploadAuthSigDocs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadAuthSigDocs(@RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                       @RequestParam("fileDetails") List<String> fileDetails,
                                                       @RequestParam("documentType") String documentType,
                                                       @RequestParam("identityNumber") String identityNumber,
                                                       @RequestParam("expiryDate") String expiryDate,
                                                       @RequestAttribute("Authorization") String txn,
                                                       HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.uploadAuthSigDocs(txn, files, fileDetails, documentType,
                identityNumber, expiryDate, httpServletRequest,
                log);
    }

    @PostMapping("submitAuthSigProof")
    public ResponseEntity<?> lankaPaySubmitAuthSigDoc(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest, @RequestParam Map<String, MultipartFile> files) {
        return OrgEnrollImpl.lankaPayAuthSigProofDoc(txn, httpServletRequest, files, log);
    }

    @PostMapping("proceedVideoRecordingForOrgAuth")
    public ResponseEntity<?> proceedVideoRecordingForOrgAuth(@RequestAttribute("Authorization") String txn, @RequestBody Map<String, String> json, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.proceedVideoRecordingForOrgAuth(txn, json, httpServletRequest, log);
    }

    @PostMapping("generatePinForAuthSig")
    public ResponseEntity<?> generatePinForAuthSig(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.generatePinForAuthSig(txn, json, httpServletRequest, log);
    }

    @GetMapping("loadConsentPdfForOrg")
    @ResponseBody
    public ResponseEntity<?> getConsentPdf(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.getConsentPdfForOrg(httpServletRequest);
    }

    @RequestMapping(value = "submitConsentPageForOrgAuth", method = {RequestMethod.POST})
    public ResponseEntity<?> submitConsentPageForInd(@RequestAttribute("Authorization") String txn, HttpServletRequest httpServletRequest) {
        return OrgEnrollImpl.submitConsentPageForOrg(txn, httpServletRequest, log);
    }


}