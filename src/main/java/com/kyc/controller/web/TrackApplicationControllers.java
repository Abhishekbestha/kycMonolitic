package com.kyc.controller.web;

import com.kyc.service.impl.TrackApplicationImpl;
import com.kyc.utils.logs.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/web")
public class TrackApplicationControllers {

    private static LoggerFactory<?> log = null;

    @Autowired
    public TrackApplicationControllers(LoggerFactory<?> loggerFactory) {
        log = loggerFactory;
    }

    @RequestMapping(value = "loadTrackApplicationList", method = {RequestMethod.POST})
    public ResponseEntity<?> loadTrackApplicationList(@RequestAttribute("Authorization") String txn, @RequestAttribute("mobileNumber") String mobileNumber, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.getApplicantActiveList(txn, mobileNumber, httpServletRequest, log);
    }

    @RequestMapping(value = "getTrackApplicantInfo", method = {RequestMethod.POST})
    public ResponseEntity<?> getTrackApplicantInfo(@RequestAttribute("Authorization") String txn, @RequestAttribute("mobileNumber") String mobileNumber, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.getTrackApplicantInfo(txn, mobileNumber, json, httpServletRequest, log);
    }

    @RequestMapping(value = "reUploadDocument", method = {RequestMethod.POST})
    public ResponseEntity<?> reUploadDocument(@RequestAttribute("Authorization") String txn,
                                            @RequestParam("type") String type,
                                            @RequestParam("file") MultipartFile file,
                                            HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.reUploadDocument(txn, type, file, httpServletRequest, log);
    }

    @RequestMapping(value = "reUploadMultipleDocuments", method = {RequestMethod.POST})
    public ResponseEntity<?> reUploadMultipleDocuments(@RequestAttribute("Authorization") String txn,
                                                     @RequestParam Map<String, MultipartFile> files,
                                                     @RequestParam("docIds") String[] docIdsArray,
                                                     @RequestParam("encId") String encId,
                                                     HttpServletRequest httpServletRequest) {
        // Convert map values to list and array to list
        List<MultipartFile> filesList = new ArrayList<>(files.values());
        List<String> docIds = docIdsArray != null ? List.of(docIdsArray) : List.of();

        return TrackApplicationImpl.reUploadMultipleDocuments(txn, filesList, docIds, encId, httpServletRequest, log);
    }

    @RequestMapping(value = "loadUserDataRedoVideo", method = {RequestMethod.POST})
    public static ResponseEntity<?> loadUserDataRedoVideo(@RequestAttribute("Authorization")String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.loadUserDataRedoVideo(txn, json, httpServletRequest, log);
    }

    @RequestMapping(value = "reuploadVideoRecording", method = {RequestMethod.POST})
    public ResponseEntity<?> reUploadVideoRecording(@RequestAttribute("Authorization") String txn,
                                                   @RequestParam("file") MultipartFile file,
                                                   @RequestParam("encId") String encId,
                                                   HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.reUploadVideoRecording(txn, file, encId, httpServletRequest, log);
    }

    @RequestMapping(value = "continueKyc", method = {RequestMethod.POST})
    public ResponseEntity<?> continueKyc(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.continueKyc(txn, json, httpServletRequest, log);
    }

    @RequestMapping(value = "logout", method = {RequestMethod.POST})
    public ResponseEntity<?> logout(@RequestAttribute("Authorization") String txn, @RequestBody String json, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.logout(txn, json, httpServletRequest, log);
    }

    @RequestMapping(value = "loadPlansList", method = {RequestMethod.POST})
    public ResponseEntity<?> loadActivePlansList(@RequestAttribute("Authorization") String txn, @RequestAttribute("mobileNumber") String mobileNumber, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.getActivePlansList(txn, mobileNumber, httpServletRequest, log);
    }

    @RequestMapping(value = "loadHistoricalPlansList", method = {RequestMethod.POST})
    public ResponseEntity<?> loadHistoricalPlansList(@RequestAttribute("Authorization") String txn, @RequestAttribute("mobileNumber") String mobileNumber, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.getHistoricalPlansList(txn, mobileNumber, httpServletRequest, log);
    }

    @RequestMapping(value = "loadHistoricalKycAccountsList", method = {RequestMethod.POST})
    public ResponseEntity<?> loadHistoricalKycAccountsList(@RequestAttribute("Authorization") String txn, @RequestAttribute("mobileNumber") String mobileNumber, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.getHistoricalKycAccountsList(txn, mobileNumber, httpServletRequest, log);
    }

    @RequestMapping(value = "getApplicationCounts", method = {RequestMethod.POST})
    public ResponseEntity<?> getApplicationCounts(@RequestAttribute("Authorization") String txn, @RequestAttribute("mobileNumber") String mobileNumber, HttpServletRequest httpServletRequest) {
        return TrackApplicationImpl.getApplicationCounts(txn, mobileNumber, httpServletRequest, log);
    }
}
