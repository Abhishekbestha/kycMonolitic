package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.controller.api.GenerateToken;
import com.kyc.controller.api.TransactionInit;
import com.kyc.core.config.AppProperties;
import com.kyc.core.enums.Status;
import com.kyc.core.logs.Logger;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.core.utils.FileHandler;
import com.kyc.model.api.*;
import com.kyc.model.kyc.InternalJson;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.SubscriberSql;
import com.kyc.service.sql.TrackApplicationSql;
import com.kyc.service.sql.TransactionsSql;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrackApplicationImpl {

    public static ResponseEntity<?> getApplicantActiveList(String txn, String mobileNumber, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            List<Map<String, String>> applicantDetails = TrackApplicationSql.fetchKycActiveRecordsList(mobileNumber);

            additionalDetails.put("infoList", applicantDetails);
            response.getDetails().setAdditionalDetails(additionalDetails);
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-037");
            response.setMessage("Contact Admin Support");
            log.error("getApplicantList", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getTrackApplicantInfo(String txn, String mobileNumber, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> responseBody = new HashMap<>();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        try {
            // Session check
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            Map<String, Object> data = gson.fromJson(json, Map.class);
            String encId = (String) data.getOrDefault("encId", "");

            if (encId != null && !encId.isBlank()) {
                String decryptedId = CodecUtils.AesDecrypt(encId, AppProperties.masProps().getAES_KEY());
                if (decryptedId == null || decryptedId.isBlank()) {
                    response.setStatus(false);
                    response.setMessage("Invalid Record.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                // Extract KYC ID and mobile
                String[] idParts = decryptedId.split("\\|");
                if (idParts.length != 3) {
                    response.setStatus(false);
                    response.setMessage("Invalid Record.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

                kycId = Integer.parseInt(idParts[0]);
                mobileNumber = idParts[1];
            } else {
                Map<String, Object> fetchTxnConfig = CommonSql.fetchTxnConfig(Long.parseLong(String.valueOf(txnId)));
                String orgName = (String) fetchTxnConfig.getOrDefault("org_name", "");
                Map<String, Object> getKycDetails = TrackApplicationSql.getKycDetailsForTackApplication(mobileNumber, orgName);
                kycId = CommonUtils.safeParseInt((String) getKycDetails.getOrDefault("kyc_id", ""));
                String txnIdStr = (String) getKycDetails.getOrDefault("txn_id", "");
                responseBody.put("encId", CodecUtils.AesEncrypt(kycId + "|" + mobileNumber + "|" + txnIdStr, AppProperties.masProps().getAES_KEY()));
            }
            // Fetch KYC JSON
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            // Fetch applicant KYC record
            Map<String, String> fetchKycRecord = TrackApplicationSql.fetchTrackKycRecord(mobileNumber, kycId);
            String name = fetchKycRecord.getOrDefault("name", "");
            String kycType = fetchKycRecord.getOrDefault("kyc_type", "");
            String statusname = fetchKycRecord.getOrDefault("statusname", "");
            String nic = fetchKycRecord.getOrDefault("nic", "");
            String email = fetchKycRecord.getOrDefault("email", "");
            String applicationNo = fetchKycRecord.getOrDefault("application_no", "");
            String userRole = fetchKycRecord.getOrDefault("role", "");
            String organizationName = fetchKycRecord.getOrDefault("organization_name", "");
            String organizationType = fetchKycRecord.getOrDefault("org_type", "");
            String username = fetchKycRecord.getOrDefault("username", "");

            // Build applicant info
            Map<String, Object> applicantInfo = new HashMap<>();
            applicantInfo.put("applicationNo", applicationNo);
            applicantInfo.put("name", name);
            applicantInfo.put("email", email);
            applicantInfo.put("mobile", mobileNumber);
            applicantInfo.put("kycType", kycType);
            applicantInfo.put("userRole", userRole);
            applicantInfo.put("nic", nic);
            applicantInfo.put("orgName", organizationName);
            applicantInfo.put("orgType", organizationType);
            applicantInfo.put("username", username);

            // Timeline steps
            List<Map<String, Object>> timeline = new ArrayList<>();

            Map<String, Object> mobileStep = new HashMap<>();
            mobileStep.put("title", "Mobile Verification");
            mobileStep.put("details", internalJson.getVerificationDetails().getMobile().getValidatedTime());
            String mobileStatus = switch (internalJson.getVerificationDetails().getMobile().getStatus()) {
                case 0 -> "pending";
                case 1 -> "completed";
                case 2 -> "marked discrepancy";
                default -> "pending";
            };
            mobileStep.put("status", mobileStatus);
            timeline.add(mobileStep);

            Map<String, Object> emailStep = new HashMap<>();
            emailStep.put("title", "Email Verification");
            emailStep.put("details", internalJson.getVerificationDetails().getEmail().getValidatedTime());
            String emailStatus = switch (internalJson.getVerificationDetails().getEmail().getStatus()) {
                case 0 -> "pending";
                case 1 -> "completed";
                case 2 -> "marked discrepancy";
                default -> "pending";
            };
            emailStep.put("status", emailStatus);
            timeline.add(emailStep);

            Map<String, Object> documentStep = new HashMap<>();
            documentStep.put("title", "Documents Updated");
            documentStep.put("details", internalJson.getVerificationDetails().getDocument().getValidatedTime());
            String documentStatus = switch (internalJson.getVerificationDetails().getDocument().getStatus()) {
                case 0 -> "pending";
                case 1 -> "completed";
                case 2 -> "marked discrepancy";
                default -> "pending";
            };
            documentStep.put("status", documentStatus);
            timeline.add(documentStep);

            Map<String, Object> videoStep = new HashMap<>();
            videoStep.put("title", "Applicant Video Recording");

            // Check for video discrepancy details
            String videoDetails = internalJson.getVerificationDetails().getVideo().getValidatedTime();
            String videoDiscrepancyReason = "";

            // Find video file details for discrepancy reason
            for (InternalJson.FileObject fileObj : internalJson.getFileDetails()) {
                if ("video_recording".equals(fileObj.getIdentifier()) && "2".equals(fileObj.getIsActiveStatus())) {
                    videoDiscrepancyReason = fileObj.getDiscrepancyReason();
                    break;
                }
            }

            String videoStatus = switch (internalJson.getVerificationDetails().getVideo().getStatus()) {
                case 0 -> "pending";
                case 1 -> "completed";
                case 2 -> "marked discrepancy";
                default -> "pending";
            };

            // Add discrepancy reason to details if status is marked discrepancy
            if ("marked discrepancy".equals(videoStatus) && !videoDiscrepancyReason.isEmpty()) {
                videoDetails = (videoDetails != null ? videoDetails : "N/A") + " | Reason: " + videoDiscrepancyReason;
            }

            videoStep.put("details", videoDetails);
            videoStep.put("status", videoStatus);
            timeline.add(videoStep);

            // Approval timeline
            List<Map<String, Object>> approvalTimeline = new ArrayList<>();
            Map<String, Object> approvalStepLevel = new HashMap<>();
            String getOverallKycStatus = CommonSql.fetchKycStatus(kycId);
            approvalStepLevel.put("title", "Application Status");
            approvalStepLevel.put("status", getOverallKycStatus);
            approvalTimeline.add(approvalStepLevel);

            // Final response structure
            responseBody.put("overallStatus", statusname);
            responseBody.put("progress", 100);
            responseBody.put("applicant", applicantInfo);
            responseBody.put("timeline", timeline);
            responseBody.put("approvalTimeline", approvalTimeline);
            responseBody.put("fileDetails", internalJson.getFileDetails());

            response.setStatus(true);
            response.getDetails().setAdditionalDetails(responseBody);

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-038");
            response.setMessage("Contact Admin Support");
        }

        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> reUploadDocument(String txn, String type, MultipartFile file, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        try {
            // Session validation
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            // File validation
            if (file == null || file.isEmpty()) {
                response.setStatus(false);
                response.setMessage("No file uploaded.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Get KYC JSON
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            // Process file based on type
            if ("document".equals(type)) {
                // Find an existing document with discrepancy status for reupload
                InternalJson.FileObject existingDocFile = null;
                for (InternalJson.FileObject fileObj : internalJson.getFileDetails()) {
                    if ("2".equals(fileObj.getIsActiveStatus()) && !"video_recording".equals(fileObj.getIdentifier())) {
                        existingDocFile = fileObj;
                        break; // Use the first eligible document found
                    }
                }

                // Handle document reupload
                Map<String, Object> storeFile = FileHandler.saveFileConfig(httpServletRequest, "pdfs",
                        org.bouncycastle.util.encoders.Base64.toBase64String(file.getBytes()), "application/pdf");

                Object statusObj = storeFile.get("status");
                if (Status.Success.equals(statusObj)) {
                    String fileUrl = String.valueOf(storeFile.get("message"));
                    String fileType = String.valueOf(storeFile.get("type"));

                    if (existingDocFile != null) {
                        // Add file to JSON using same identifier and DisplayName as existing discrepancy record
                        FileHandler.addFileDetailToJson(internalJson, fileType, existingDocFile.getIdentifier(),
                                existingDocFile.getDisplayName(), fileUrl, existingDocFile.getExpiryDate(),
                                existingDocFile.getFrontID(), existingDocFile.getBackID(), "",
                                existingDocFile.getIdentifierData(), existingDocFile.getIdentifierExpDate());

                        // Mark the discrepancy record as inactive
                        existingDocFile.setIsActiveStatus("0");
                    } else {
                        // Fallback to generic reupload if no specific discrepancy document found
                        FileHandler.addFileDetailToJson(internalJson, fileType, "reupload_document", "Document Reupload", fileUrl, "", "", "", "", "", "");
                    }

                    // Reset document verification status to pending
                    internalJson.getVerificationDetails().getDocument().setStatus(1);
                    internalJson.getVerificationDetails().getDocument().setIpAddress(ipAddress);
                    internalJson.getVerificationDetails().getDocument().setValidatedTime(DateTimeUtils.getIstTimeStamp());
                } else {
                    response.setStatus(false);
                    response.setMessage("Failed to store document.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }

            } else if ("video".equals(type)) {
                // Find existing video with discrepancy status for reupload
                InternalJson.FileObject existingVideoFile = null;
                for (InternalJson.FileObject fileObj : internalJson.getFileDetails()) {
                    if ("2".equals(fileObj.getIsActiveStatus()) && "video_recording".equals(fileObj.getIdentifier())) {
                        existingVideoFile = fileObj;
                        break; // Use the first eligible video found
                    }
                }

                // Handle video reupload
                String videoData = org.bouncycastle.util.encoders.Base64.toBase64String(file.getBytes());
                Map<String, Object> storeVideo = FileHandler.saveFileConfig(httpServletRequest, "videos", videoData, "video/mp4");

                Object statusObj = storeVideo.get("status");
                if (Status.Success.equals(statusObj)) {
                    String fileUrl = String.valueOf(storeVideo.get("message"));
                    String fileType = String.valueOf(storeVideo.get("type"));

                    if (existingVideoFile != null) {
                        // Add file to JSON using same identifier and DisplayName as existing discrepancy record
                        FileHandler.addFileDetailToJson(internalJson, fileType, existingVideoFile.getIdentifier(),
                                existingVideoFile.getDisplayName(), fileUrl, existingVideoFile.getExpiryDate(),
                                existingVideoFile.getFrontID(), existingVideoFile.getBackID(), "",
                                existingVideoFile.getIdentifierData(), existingVideoFile.getIdentifierExpDate());

                        // Mark the discrepancy record as inactive
                        existingVideoFile.setIsActiveStatus("0");
                    } else {
                        // Fallback to generic reupload if no specific discrepancy video found
                        FileHandler.addFileDetailToJson(internalJson, fileType, "video_recording", "Video Recording", fileUrl, "", "", "", "", "", "");
                    }

                    // Reset video verification status to pending
                    internalJson.getVerificationDetails().getVideo().setStatus(1);
                    internalJson.getVerificationDetails().getVideo().setIpAddress(ipAddress);
                    internalJson.getVerificationDetails().getVideo().setValidatedTime(DateTimeUtils.getIstTimeStamp());
                } else {
                    response.setStatus(false);
                    response.setMessage("Failed to store video.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            } else {
                response.setStatus(false);
                response.setMessage("Invalid upload type.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(kycId);
            String mobile = (String) getSubscriberDetails.getOrDefault("mobile", "");
            int userType = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("user_type", 0));
            int userRole = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("role", 0));
            int orgId = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("org_id", 0));
            CommonImpl.kycStatusUpdateForMarkedDiscrepancy(internalJson, kycId, ipAddress, userType, userRole, mobile, orgId);

            // Save updated JSON
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));

            response.setStatus(true);
            response.setMessage("File uploaded successfully. Verification status has been reset to pending.");

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-039");
            response.setMessage("Contact Admin Support");
            log.error("reUploadDocument", kycId, e);
        }

        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> reUploadMultipleDocuments(String txn, List<MultipartFile> files, List<String> docIds, String encId, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

        try {
            // Session validation
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Decrypt encId to get kycId (following getTrackApplicantInfo pattern)
            String decryptedId = CodecUtils.AesDecrypt(encId, AppProperties.masProps().getAES_KEY());
            if (decryptedId == null || decryptedId.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid Record.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Extract KYC ID and mobile
            String[] idParts = decryptedId.split("\\|");
            if (idParts.length != 3) {
                response.setStatus(false);
                response.setMessage("Invalid Record.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            kycId = Integer.parseInt(idParts[0]);
            String mobileNumber = idParts[1];

            // Validate input
            if (files == null || files.isEmpty()) {
                response.setStatus(false);
                response.setMessage("No files uploaded.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            if (docIds == null || docIds.size() != files.size()) {
                response.setStatus(false);
                response.setMessage("Mismatch between files and document identifiers.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Get KYC JSON
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            int successfulUploads = 0;
            StringBuilder uploadResults = new StringBuilder();

            // Process each file
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                String docId = docIds.get(i);

                if (file.isEmpty()) {
                    uploadResults.append("File for document ").append(docId).append(" is empty. ");
                    continue;
                }

                // Find existing FileDetails entry to get metadata
                InternalJson.FileObject existingFile = null;
                for (InternalJson.FileObject fileObj : internalJson.getFileDetails()) {
                    if (docId.equals(fileObj.getIdentifier()) && "2".equals(fileObj.getIsActiveStatus())) {
                        existingFile = fileObj;
                        break;
                    }
                }

                if (existingFile == null) {
                    uploadResults.append("Document ").append(docId).append(" not found or not eligible for reupload. ");
                    continue;
                }

                try {
                    // Save file using FileHandler
                    Map<String, Object> storeFile = FileHandler.saveFileConfig(httpServletRequest, "pdfs",
                            org.bouncycastle.util.encoders.Base64.toBase64String(file.getBytes()), "application/pdf");

                    Object statusObj = storeFile.get("status");
                    if (Status.Success.equals(statusObj)) {
                        String fileUrl = String.valueOf(storeFile.get("message"));
                        String fileType = String.valueOf(storeFile.get("type"));

                        // Create new FileDetails entry with same metadata as the discrepancy record
                        FileHandler.addFileDetailToJson(internalJson, fileType, existingFile.getIdentifier(),
                                existingFile.getDisplayName(), fileUrl, existingFile.getExpiryDate(),
                                existingFile.getFrontID(), existingFile.getBackID(), "",
                                existingFile.getIdentifierData(), existingFile.getIdentifierExpDate());

                        // Mark the discrepancy record as inactive (IsActiveStatus = 0)
                        existingFile.setIsActiveStatus("0");

                        successfulUploads++;
                        uploadResults.append("Document ").append(existingFile.getDisplayName()).append(" uploaded successfully. ");

                    } else {
                        String error = String.valueOf(storeFile.get("error"));
                        log.debug("File save failed for " + docId + ": " + error, kycId);
                        uploadResults.append("Failed to save document ").append(docId).append(". ");
                    }

                } catch (Exception fileException) {
                    log.error("Error processing file for document " + docId, kycId, fileException);
                    uploadResults.append("Error processing document ").append(docId).append(". ");
                }
            }

            // Update document verification status based on results
            if (successfulUploads > 0) {
                // Reset document verification status to pending for review
                internalJson.getVerificationDetails().getDocument().setStatus(1);
                internalJson.getVerificationDetails().getDocument().setIpAddress(ipAddress);
                internalJson.getVerificationDetails().getDocument().setValidatedTime(DateTimeUtils.getIstTimeStamp());

                Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(kycId);
                String mobile = (String) getSubscriberDetails.getOrDefault("mobile", "");
                int userType = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("user_type", 0));
                int userRole = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("role", 0));
                int orgId = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("org_id", 0));
                CommonImpl.kycStatusUpdateForMarkedDiscrepancy(internalJson, kycId, ipAddress, userType, userRole, mobile, orgId);

                // Save updated JSON
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));

                response.setStatus(true);
                response.setMessage(String.format("Successfully uploaded %d out of %d documents. %s",
                        successfulUploads, files.size(), uploadResults));
            } else {
                response.setStatus(false);
                response.setMessage("No documents were uploaded successfully. " + uploadResults);
            }

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-040");
            response.setMessage("Contact Admin Support");
            log.error("reUploadMultipleDocuments", kycId, e);
        }

        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> loadUserDataRedoVideo(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String encId = (String) data.getOrDefault("encId", "");

            String decryptedId = CodecUtils.AesDecrypt(encId, AppProperties.masProps().getAES_KEY());
            if (decryptedId == null || decryptedId.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid Record.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Extract KYC ID and mobile
            String[] idParts = decryptedId.split("\\|");
            if (idParts.length != 3) {
                response.setStatus(false);
                response.setMessage("Invalid Record.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            kycId = Integer.parseInt(idParts[0]);
            if (kycId == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String mobileNumber = idParts[1];
            String txnIdStr = idParts[2];
            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);

            Integer subscriberId = CommonSql.getSubscriberIdByKycId(kycId);
            Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
            String mobileNoFromDb = (String) fetchSubscriberDetails.getOrDefault("mobile", "");
            String emailFromDb = (String) fetchSubscriberDetails.getOrDefault("email", "");
            String nameFromDb = (String) fetchSubscriberDetails.getOrDefault("name", "");
            String tinFromDb = (String) fetchSubscriberDetails.getOrDefault("tin", "");

            Map<String, Object> map = new HashMap<>();
            map.put("applicantName", nameFromDb);
            map.put("applicantMobile", CommonUtils.maskMobile(mobileNoFromDb));
            map.put("applicantEmail", CommonUtils.maskEmail(emailFromDb));
            map.put("applicantNIC", tinFromDb);
            map.put("applicantDob", internalJson.getKycDetails().getIndividualApplicantDetails().getDateOfBirth());

            String videoOtp = CommonUtils.videoGenerateOtp();
            map.put("videoOtp", videoOtp);
            map.put("encVideoCode", CodecUtils.AesEncrypt(videoOtp, AppProperties.masProps().getAES_KEY()));

            response.setStatus(true);
            response.getDetails().setAdditionalDetails(map);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-045");
            response.setMessage("Contact Admin Support");
            log.error("loadUserData", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> reUploadVideoRecording(String txn, MultipartFile file, String encId, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        int kycId = 0;

        try {
            if (encId.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Missing application identifier.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Decrypt encId to get kycId (following getTrackApplicantInfo pattern)
            try {
                String decryptedId = CodecUtils.AesDecrypt(encId, AppProperties.masProps().getAES_KEY());
                assert decryptedId != null;
                String[] idParts = decryptedId.split("\\|");
                kycId = Integer.parseInt(idParts[0]);
            } catch (Exception e) {
                log.error("Error decrypting encId: " + e.getMessage(), kycId, e);
                response.setStatus(false);
                response.setErrorCode("ERR-041");
                response.setMessage("Invalid application identifier.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // File validation
            if (file == null || file.isEmpty()) {
                response.setStatus(false);
                response.setMessage("No video file uploaded.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Get KYC JSON data
            String kycGetJson = CommonSql.getKycJson(kycId);
            if (kycGetJson == null || kycGetJson.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Application record not found.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            // Find existing video_recording FileObject with discrepancy status
            InternalJson.FileObject existingVideoFile = null;
            for (InternalJson.FileObject fileObj : internalJson.getFileDetails()) {
                if ("video_recording".equals(fileObj.getIdentifier()) && "2".equals(fileObj.getIsActiveStatus())) {
                    existingVideoFile = fileObj;
                    break;
                }
            }

            if (existingVideoFile == null) {
                response.setStatus(false);
                response.setMessage("No video discrepancy record found for reupload.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Store video file
            Map<String, Object> storeFile = FileHandler.saveFileConfig(httpServletRequest, "videos",
                    org.bouncycastle.util.encoders.Base64.toBase64String(file.getBytes()), "video/mp4");

            Object statusObj = storeFile.get("status");
            if (Status.Success.equals(statusObj)) {
                String fileUrl = String.valueOf(storeFile.get("message"));
                String fileType = String.valueOf(storeFile.get("type"));

                // Add new video file to JSON using same identifier and DisplayName as existing discrepancy record
                FileHandler.addFileDetailToJson(internalJson, fileType, existingVideoFile.getIdentifier(),
                        existingVideoFile.getDisplayName(), fileUrl, existingVideoFile.getExpiryDate(),
                        existingVideoFile.getFrontID(), existingVideoFile.getBackID(), "",
                        existingVideoFile.getIdentifierData(), existingVideoFile.getIdentifierExpDate());

                // Mark the discrepancy record as inactive (IsActiveStatus = 0)
                existingVideoFile.setIsActiveStatus("0");

                // Update video verification status to upload completed
                internalJson.getVerificationDetails().getVideo().setStatus(1);
                internalJson.getVerificationDetails().getVideo().setIpAddress(ipAddress);
                internalJson.getVerificationDetails().getVideo().setValidatedTime(DateTimeUtils.getIstTimeStamp());

                Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(kycId);
                String mobile = (String) getSubscriberDetails.getOrDefault("mobile", "");
                int userType = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("user_type", 0));
                int userRole = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("role", 0));
                int orgId = CommonUtils.safeParseInt((String) getSubscriberDetails.getOrDefault("org_id", 0));
                CommonImpl.kycStatusUpdateForMarkedDiscrepancy(internalJson, kycId, ipAddress, userType, userRole, mobile, orgId);

                // Save updated JSON
                CommonSql.setKycJson(kycId, gson.toJson(internalJson));

                response.setStatus(true);
                response.setMessage("Video recording uploaded successfully.");
                log.debug("Video reupload successful for kycId: " + kycId, kycId);

            } else {
                String error = String.valueOf(storeFile.get("error"));
                log.debug("Video file save failed: " + error, kycId);
                response.setStatus(false);
                response.setMessage("Failed to save video file: " + error);
            }

        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-042");
            response.setMessage("Contact Admin Support");
            log.error("reuploadVideoRecording", kycId, e);
        }

        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> continueKyc(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            // Session check
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Parse request
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String encId = (String) data.getOrDefault("encId", "");

            String decryptedId = CodecUtils.AesDecrypt(encId, AppProperties.masProps().getAES_KEY());
            if (decryptedId == null || decryptedId.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid Record.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Extract KYC ID and mobile
            String[] idParts = decryptedId.split("\\|");
            if (idParts.length != 3) {
                response.setStatus(false);
                response.setMessage("Invalid Record.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            kycId = Integer.parseInt(idParts[0]);
            if (kycId == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String mobileNumber = idParts[1];
            String txnIdStr = idParts[2];
            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
            Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(kycId);
            String kycStatusStr = (String) getSubscriberDetails.getOrDefault("kyc_status", "");
            String txnStr = (String) getSubscriberDetails.getOrDefault("txn_id", "");
            int kycStatus = CommonUtils.safeParseInt(kycStatusStr);
            int txnId = CommonUtils.safeParseInt(txnIdStr);

            if (kycStatus != 2) {
                response.setStatus(false);
                response.setMessage("Invalid KYC status to continue.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            Map<String, Object> getTransactionNo = TransactionsSql.getTransactionNoWithTxnId(txnId);
            String txnNoStr = (String) getTransactionNo.getOrDefault("transaction_number", "");
            Map<String, Object> jsonHeaderForFlow = new HashMap<>();
            jsonHeaderForFlow.put("ts", DateTimeUtils.getIstTimeStamp());
            jsonHeaderForFlow.put("mobileNumber", mobileNumber);
            jsonHeaderForFlow.put("rawTxn", txnNoStr);
            String jsonValue = gson.toJson(jsonHeaderForFlow);
            String encJsonValue = CodecUtils.AesEncrypt(jsonValue, AppProperties.masProps().getAES_KEY());
            assert encJsonValue != null;
            additionalDetails.put("txn", encJsonValue);
            response.getDetails().setAdditionalDetails(additionalDetails);

            String getCurrentStep = CommonSql.subscriberActivity(txnId, "", ipAddress, "FETCH");
            response.setStatus(true);
            response.getDetails().getRedirectionDetails().setNextPage(getCurrentStep);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-043");
            response.setMessage("Contact Admin Support");
            log.error("continueKyc", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> logout(String txn, String json, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            String ts = DateTimeUtils.getIstTimeStamp();
            String genTxn = CodecUtils.uuid();
            GenerateTokenReq generateTokenReq = new GenerateTokenReq();
            generateTokenReq.getMeta().setVer("1.0");
            generateTokenReq.getMeta().setTs(ts);
            generateTokenReq.getMeta().setTxn(genTxn);
            generateTokenReq.getMeta().setHash(CodecUtils.sha256(genTxn + ts + "569772275181"));
            generateTokenReq.getRequest().setClientCode("260449");

            String generateTokenStr = gson.toJson(generateTokenReq);
            ResponseEntity<?> generateTokenResp = GenerateToken.createToken(generateTokenStr);
            String generateTokenRespStr = (String) generateTokenResp.getBody();

            GenerateTokenResp generateTokenRespObj = gson.fromJson(generateTokenRespStr, GenerateTokenResp.class);

            InitiateTxnReq initiateTxnReq = new InitiateTxnReq();
            initiateTxnReq.getMeta().setVer("1.0");
            initiateTxnReq.getMeta().setTs(ts);
            initiateTxnReq.getMeta().setTxn(genTxn);
            initiateTxnReq.getMeta().setHash(CodecUtils.sha256(genTxn + ts + "569772275181"));
            initiateTxnReq.getRequest().getAuthentication().setClientCode("260449");
            initiateTxnReq.getRequest().getAuthentication().setToken(generateTokenRespObj.getResponse().getToken());
            initiateTxnReq.getRequest().getWorkflowDetails().setWorkflowid("a92ce30c");
            initiateTxnReq.getRequest().getBrandingDetails().setLeftLogoTemplateID("905618f434a84cb69f766a7ef0a65a53");
            initiateTxnReq.getRequest().getBrandingDetails().setRightLogoTemplateID("e4a1efd2760249b79b08d014cbcb8d9c");
            initiateTxnReq.getRequest().getUrls().setRedirectionURL("https://www.lankapay.net/en");
            initiateTxnReq.getRequest().getUrls().setCallBackURL("");

            String initiateTxnStr = gson.toJson(initiateTxnReq);
            ResponseEntity<?> initiateTxnResp = TransactionInit.initiateTxn(initiateTxnStr, httpServletRequest);
            String initiateTxnRespStr = (String) initiateTxnResp.getBody();

            InitTxnResponse initTxnResponse = gson.fromJson(initiateTxnRespStr, InitTxnResponse.class);
            if (initTxnResponse.isStatus()) {
                response.setStatus(true);
                response.getDetails().setAdditionalDetails(additionalDetails);
                response.getDetails().getRedirectionDetails().setNextPage(httpServletRequest.getContextPath() + "/index?txnref=" + initTxnResponse.getTxnref());
            } else {
                response.setStatus(false);
                response.setMessage(initTxnResponse.getErrorMessage());
            }
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-044");
            response.setMessage("Contact Admin Support");
            log.error("getApplicantList", 0, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getActivePlansList(String txn, String mobileNumber, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            List<Map<String, String>> applicantDetails = TrackApplicationSql.getActivePlansList(mobileNumber);

            additionalDetails.put("plansList", applicantDetails);
            response.getDetails().setAdditionalDetails(additionalDetails);
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-037");
            response.setMessage("Contact Admin Support");
            log.error("getApplicantList", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getHistoricalPlansList(String txn, String mobileNumber, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            List<Map<String, String>> historicalPlans = TrackApplicationSql.getHistoricalPlansList(mobileNumber);

            additionalDetails.put("historicalPlansList", historicalPlans);
            response.getDetails().setAdditionalDetails(additionalDetails);
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-038");
            response.setMessage("Contact Admin Support");
            log.error("getHistoricalPlansList", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getHistoricalKycAccountsList(String txn, String mobileNumber, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            List<Map<String, String>> historicalKycAccounts = TrackApplicationSql.fetchKycHistoricalRecordsList(mobileNumber);

            additionalDetails.put("infoList", historicalKycAccounts);
            response.getDetails().setAdditionalDetails(additionalDetails);
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-039");
            response.setMessage("Contact Admin Support");
            log.error("getHistoricalKycAccountsList", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> getApplicationCounts(String txn, String mobileNumber, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        int kycId = 0;
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        try {
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(txn);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            kycId = (int) fetchBaseData.getOrDefault("kycId", 0);

            if (mobileNumber.isBlank()) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Get all counts
            int activeKycCount = TrackApplicationSql.getActiveKycCountByMobile(mobileNumber);
            int activePlansCount = TrackApplicationSql.getActivePlansCountByMobile(mobileNumber);
            int historicalKycCount = TrackApplicationSql.getHistoricalKycCountByMobile(mobileNumber);
            int historicalPlansCount = TrackApplicationSql.getHistoricalPlansCountByMobile(mobileNumber);

            additionalDetails.put("activeKycCount", activeKycCount);
            additionalDetails.put("activePlansCount", activePlansCount);
            additionalDetails.put("historicalKycCount", historicalKycCount);
            additionalDetails.put("historicalPlansCount", historicalPlansCount);

            response.getDetails().setAdditionalDetails(additionalDetails);
            response.setStatus(true);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-040");
            response.setMessage("Contact Admin Support");
            log.error("getApplicationCounts", kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }
}
