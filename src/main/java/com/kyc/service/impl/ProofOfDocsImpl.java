package com.kyc.service.impl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.kyc.core.logs.Logger;
import com.kyc.model.kyc.InternalJson;
import com.kyc.model.api.WebResponse;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.DocsSql;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.FileHandler;
import com.kyc.core.enums.Status;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.validators.InputValidator;
import com.kyc.validators.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.bouncycastle.util.encoders.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProofOfDocsImpl {

    public static ResponseEntity<?> handleProofOfIdentity(int kycId, WebResponse response, String kycGetJson, List<MultipartFile> files, List<String> fileDetails, String documentType, String identityNumber, String expiryDate, HttpServletRequest httpServletRequest, Logger<Class<?>> log) throws Exception {
        String fileStorageType, identifier = "", displayName = "";
        Gson gson = new Gson();
        InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
        if (documentType == null || documentType.trim().isEmpty()) {
            response.setStatus(false);
            response.setMessage("DocumentType is required.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(gson.toJson(response));
        }
        boolean verifyDocIdentifier = DocsSql.checkDocIdentifier(documentType);
        if (!verifyDocIdentifier) {
            response.setStatus(false);
            response.setMessage("Invalid DocumentType: " + documentType);
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
        if ("passport".equals(documentType)) {
            if (identityNumber == null || identityNumber.isEmpty() || expiryDate == null || expiryDate.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Both Identity Number and Expiry Date are required.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate passport number using InputValidator
            ValidationResult passportValidation = InputValidator.validatePassport(identityNumber);
            if (!passportValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(passportValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate expiry date - must be at least 30 days from today
            ValidationResult expiryValidation = InputValidator.validateExpiryDate(expiryDate, 30);
            if (!expiryValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(expiryValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            identifier = "passport";
            displayName = "Passport";
        } else if ("VotersIdentityCard".equals(documentType)) {
            if (identityNumber == null || identityNumber.isEmpty() || !CommonUtils.isValidVoterID(identityNumber)) {
                response.setStatus(false);
                response.setMessage("Invalid Voter ID Format.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            identifier = "identity_card";
            displayName = "Identity Card";
        } else if ("DrivingLicense".equals(documentType)) {
            if (identityNumber == null || identityNumber.isEmpty() || expiryDate == null || expiryDate.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Both Identity Number and Expiry Date are required.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            } else if (!CommonUtils.isValidDrivingLicense(identityNumber)) {
                response.setStatus(false);
                response.setMessage("Invalid Driving License Format.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            identifier = "driving_license";
            displayName = "Driving License";
        } else if ("nic_proof".equals(documentType)) {
            if (identityNumber == null || identityNumber.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Identity Number is required.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Validate NIC using InputValidator
            ValidationResult nicValidation = InputValidator.validateNIC(identityNumber);
            if (!nicValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(nicValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            identifier = "nic_proof";
            displayName = "NIC";
        }
        //Validation - end
        List<Map<String, String>> parsedFileDetails = new ArrayList<>();
        for (String detail : fileDetails) {
            Map<String, String> detailMap = gson.fromJson(detail, new TypeToken<Map<String, String>>() {
            }.getType());
            parsedFileDetails.add(detailMap);
        }
        String frontFileUrl = "", backFileUrl = "", fileType = "", fileURL = "", frontPdfB64 = "", backPdfB64 = "",
                frontFileToPdf = "", backFileToPdf = "";

        // Check if user already has documents (pre-filled scenario)
        boolean hasExistingFrontImage = false;
        boolean hasExistingBackImage = false;
        String existingMergedPdfUrl = "";

        for (Map<String, String> detail : parsedFileDetails) {
            fileType = detail.get("fileType");
            fileURL = detail.get("fileURL");
            if (fileURL != null && !fileURL.isEmpty()) {
                if ("FrontImage".equals(fileType)) {
                    hasExistingFrontImage = true;
                    frontFileUrl = fileURL;
                } else if ("BackImage".equals(fileType)) {
                    hasExistingBackImage = true;
                    backFileUrl = fileURL;
                }
            }
        }

        // Check if user already has a merged PDF in InternalJson for this identifier
        if (hasExistingFrontImage && hasExistingBackImage) {
            for (InternalJson.FileObject fileObj : internalJson.getFileDetails()) {
                if (identifier.equals(fileObj.getIdentifier()) &&
                        "1".equals(fileObj.getIsActiveStatus()) &&
                        fileObj.getValue() != null && !fileObj.getValue().isEmpty()) {
                    existingMergedPdfUrl = fileObj.getValue();
                    break;
                }
            }
        }

        int fileIndex = 0;
        if (files != null && !files.isEmpty()) {
            for (Map<String, String> detail : parsedFileDetails) {
                fileType = detail.get("fileType");
                fileURL = detail.get("fileURL");
                if (fileURL == null || fileURL.isEmpty()) {
                    if (fileIndex < files.size()) {
                        MultipartFile file = files.get(fileIndex++);

                        if (file != null && file.getSize() > 0) {
                            String originalFileName = file.getOriginalFilename();
                            if (originalFileName == null) continue;

                            String lowerCaseFileName = originalFileName.toLowerCase();
                            if (!(lowerCaseFileName.endsWith(".png") || lowerCaseFileName.endsWith(".jpeg") || lowerCaseFileName.endsWith(".jpg"))) {
                                response.setStatus(false);
                                response.setMessage("Only PNG/JPEG/JPG images are allowed.");
                                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(gson.toJson(response));
                            }

                            if (file.getSize() > 5 * 1024 * 1024) {
                                response.setStatus(false);
                                response.setMessage("File size should not exceed 5 MB.");
                                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(gson.toJson(response));
                            }

                            String contentType = file.getContentType();
                            String category;
                            if (contentType == null) {
                                category = "others";
                            } else if (contentType.startsWith("image/")) {
                                category = "images";
                            } else if (contentType.startsWith("video/")) {
                                category = "videos";
                            } else if (contentType.equals("application/pdf")) {
                                category = "pdfs";
                            } else if (contentType.startsWith("text/") || contentType.contains("word")) {
                                category = "docs";
                            } else {
                                category = "others";
                            }
                            if ("FrontImage".equals(fileType)) {
                                Map<String, String> docBytesToB64 = FileHandler.getFileb64(file.getInputStream(), file.getOriginalFilename(), null, "PDF");
                                frontPdfB64 = docBytesToB64.getOrDefault("fileb64", "");
                                byte[] pdfBytes = FileHandler.convertImageToPdf(new ByteArrayInputStream(Base64.decode(frontPdfB64)));
                                frontFileToPdf = Base64.toBase64String(pdfBytes);
                                Map<String, Object> storeFrontFile = FileHandler.saveFileConfig(httpServletRequest, category, frontPdfB64, contentType);
                                Object statusObj = storeFrontFile.get("status");
                                if (Status.Success.equals(statusObj)) {
                                    frontFileUrl = String.valueOf(storeFrontFile.get("message"));
                                    fileStorageType = String.valueOf(storeFrontFile.get("type"));
                                } else {
                                    String error = String.valueOf(storeFrontFile.get("error"));
                                    log.debug(error, kycId);
                                    response.setStatus(false);
                                    response.setMessage("Failed to store Photo.");
                                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                                }
                            }
                            if ("BackImage".equals(fileType)) {
                                Map<String, String> docBytesToB64 = FileHandler.getFileb64(file.getInputStream(), file.getOriginalFilename(), null, "PDF");
                                backPdfB64 = docBytesToB64.getOrDefault("fileb64", "");
                                byte[] pdfBytes = FileHandler.convertImageToPdf(new ByteArrayInputStream(Base64.decode(backPdfB64)));
                                backFileToPdf = Base64.toBase64String(pdfBytes);
                                Map<String, Object> storeBackFile = FileHandler.saveFileConfig(httpServletRequest, category, backPdfB64, contentType);
                                Object statusObj = storeBackFile.get("status");
                                if (Status.Success.equals(statusObj)) {
                                    backFileUrl = String.valueOf(storeBackFile.get("message"));
                                    fileStorageType = String.valueOf(storeBackFile.get("type"));
                                } else {
                                    String error = String.valueOf(storeBackFile.get("error"));
                                    log.debug(error, kycId);
                                    response.setStatus(false);
                                    response.setMessage("Failed to store Photo.");
                                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                                }
                            }
                        }
                    }
                }
            }
        }

        String finalPdfUrl;

        // If user has existing documents and no new files were uploaded, reuse existing merged PDF
        if (hasExistingFrontImage && hasExistingBackImage && !existingMergedPdfUrl.isEmpty() &&
                (files == null || files.isEmpty() || frontFileToPdf.isEmpty() || backFileToPdf.isEmpty())) {
            // User already has documents and merged PDF, just update the metadata
            finalPdfUrl = existingMergedPdfUrl;
            fileStorageType = "FILE_SYSTEM"; // Assuming existing files are in file system
        } else {
            // New files uploaded or need to create new merged PDF
            if (frontFileToPdf.isEmpty() || backFileToPdf.isEmpty()) {
                response.setStatus(false);
                response.setMessage("Both front and back images are required.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(gson.toJson(response));
            }

            String mergePdfs = FileHandler.mergePDFsToBase64(frontFileToPdf, backFileToPdf);
            Map<String, Object> storeFile = FileHandler.saveFileConfig(httpServletRequest, "pdfs", mergePdfs, "application/pdf");
            Object statusObj = storeFile.get("status");
            if (Status.Success.equals(statusObj)) {
                finalPdfUrl = String.valueOf(storeFile.get("message"));
                fileStorageType = String.valueOf(storeFile.get("type"));
            } else {
                String error = String.valueOf(storeFile.get("error"));
                log.debug(error, kycId);
                response.setStatus(false);
                response.setMessage("Failed to store Photo.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
        }

        FileHandler.addFileDetailToJson(internalJson, "pdf", identifier, displayName, finalPdfUrl, "", frontFileUrl, backFileUrl, "", identityNumber, expiryDate);
        CommonSql.setKycJson(kycId, gson.toJson(internalJson));
        response.setStatus(true);
        response.setMessage("Document uploaded successfully.");
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

}