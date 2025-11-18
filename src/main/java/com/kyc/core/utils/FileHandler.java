package com.kyc.core.utils;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.BadPdfFormatException;
import com.itextpdf.text.pdf.PdfCopy;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfWriter;
import com.kyc.core.config.AppProperties;
import com.kyc.core.enums.FileType;
import com.kyc.core.enums.Status;
import com.kyc.core.enums.StorageType;
import com.kyc.model.kyc.InternalJson;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.binary.Base64;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileHandler {

    public static Map<String, String> getFileb64(InputStream fileStream, String fileName, String password, String type) {
        Map<String, String> response = new HashMap<>();
        String fileb64 = "";
        try {
            if (fileStream == null) {
                response.put("status", "0");
                response.put("errorMsg", "Please select the file");
                return response;
            }
            List<String> allowedFileExtensions = Arrays.asList(".jpg", ".png", ".pdf", ".jpeg");
            String fileExtension = fileName.substring(fileName.lastIndexOf('.')).toLowerCase();
            if (!allowedFileExtensions.contains(fileExtension)) {
                response.put("status", "0");
                response.put("errorMsg", "Please select file of type: " + String.join(", ", allowedFileExtensions));
                return response;
            }
            String nameWithoutExtension = fileName.contains(".")
                    ? fileName.substring(0, fileName.lastIndexOf('.'))
                    : fileName;
//            String newFilename = nameWithoutExtension + "_" + dateForFile + fileExtension;
//            String newFilename = nameWithoutExtension + "_" + dateForFile + ".pdf";
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            byte[] bytes = baos.toByteArray();
            fileb64 = Base64.encodeBase64String(bytes);
            if (fileExtension.equals(".pdf") && "PDF".equals(type)) {
                if (password != null && !password.isEmpty()) {
                    try {
                        PdfReader pdfReader = new PdfReader(bytes, password.getBytes(StandardCharsets.US_ASCII));
                        pdfReader.close();
                    } catch (Exception e) {
                        response.put("status", "0");
                        response.put("errorMsg", "Password provided for pdf is not valid");
                        return response;
                    }
                } else {
                    try {
                        PdfReader pdfReader = new PdfReader(bytes);
                        pdfReader.close();
                    } catch (Exception e) {
                        if (e.getMessage().contains("Bad user password")) {
                            response.put("errorMsg", "PasswordProtected");
                        } else {
                            response.put("errorMsg", "The document is not in valid format");
                        }
                        response.put("status", "0");
                        return response;
                    }
                }
            }
//            if (!fileExtension.equals(".pdf") && "PDF".equals(type)) {
//                byte[] pdfBytes = convertImageToPdf(new ByteArrayInputStream(bytes));
//                fileb64 = Base64.encodeBase64String(pdfBytes);
//                response.put("status", "1");
//                response.put("fileName", nameWithoutExtension);
//                response.put("fileExtension", fileExtension);
//            }
            response.put("status", "1");
            response.put("fileName", nameWithoutExtension);
            response.put("fileb64", fileb64);
            response.put("fileExtension", fileExtension);
            return response;
        } catch (Exception ex) {
            response.put("status", "0");
            response.put("errorMsg", "An error occurred: " + ex.getMessage());
            return response;
        }
    }

    public static String convertImageToPdfBase64(String base64Image) {
        if (base64Image == null) return null;
        InputStream imageStream = CommonUtils.convertBase64ToInputStream(base64Image);
        byte[] pdfData = FileHandler.convertImageToPdf(imageStream);
        return org.bouncycastle.util.encoders.Base64.toBase64String(pdfData);
    }

    public static byte[] convertImageToPdf(InputStream imageFile) {
        byte[] pdfBytes = null;
        try {
            byte[] imageBytes = CommonUtils.inputStreamToByteArray(imageFile);
            Image image = Image.getInstance(imageBytes);
            ByteArrayOutputStream memStream = new ByteArrayOutputStream();
            Document doc = new Document(image);
            PdfWriter writer = PdfWriter.getInstance(doc, memStream);
            doc.open();
            image.setAbsolutePosition(0, 0);
            image.scaleToFit(PageSize.A4.getWidth(), PageSize.A4.getHeight());
            doc.add(image);
            doc.close();
            writer.close();
            pdfBytes = memStream.toByteArray();
        } catch (Exception e) {
            e.getStackTrace();
        }
        return pdfBytes;
    }

    public static String convertBase64ImagesToPdfBase64(List<String> base64Images) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            for (String base64Img : base64Images) {
                if (base64Img.contains(",")) {
                    base64Img = base64Img.substring(base64Img.indexOf(",") + 1);
                }

                byte[] imageBytes = Base64.decodeBase64(base64Img);
                Image image = Image.getInstance(imageBytes);

                image.scaleToFit(PageSize.A4.getWidth(), PageSize.A4.getHeight());
                image.setAlignment(Image.ALIGN_CENTER);

                document.add(image);
                document.newPage();
            }

        } catch (IOException | DocumentException e) {

        } finally {
            document.close();
        }

        return Base64.encodeBase64String(outputStream.toByteArray());
    }

    public static String mergePDFsToBase64(String... base64Pdfs) throws Exception {
        Map<String, Object> result = new HashMap<>();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, outputStream);
        document.open();

        int totalPages = 0;

        for (String base64Pdf : base64Pdfs) {
            if (base64Pdf == null || base64Pdf.trim().isEmpty()) continue;

            // Decode Base64 → PDF bytes → Reader
            byte[] pdfBytes = Base64.decodeBase64(base64Pdf);
            PdfReader reader = new PdfReader(new ByteArrayInputStream(pdfBytes));

            int numPages = reader.getNumberOfPages();
            totalPages += numPages;

            // Add all pages from this PDF
            for (int i = 1; i <= numPages; i++) {
                copy.addPage(copy.getImportedPage(reader, i));
            }

            reader.close();
        }

        document.close();

        // Convert merged PDF to Base64
        String mergedBase64Pdf = Base64.encodeBase64String(outputStream.toByteArray());

        result.put("finalPdf", mergedBase64Pdf);
        result.put("totalPages", totalPages);
//        return result;
        return mergedBase64Pdf;
    }

    private static void addPages(PdfCopy copy, PdfReader reader) throws IOException, BadPdfFormatException {
        int numberOfPages = reader.getNumberOfPages();
        for (int i = 1; i <= numberOfPages; i++) {
            copy.addPage(copy.getImportedPage(reader, i));
        }
    }

    public static Map<String, Object> saveFileConfig(HttpServletRequest httpServletRequest, String category, String file, String contentType) {
        Map<String, Object> respReturn = new HashMap<>();
        String fileName = DateTimeUtils.generateTxnIdWithDateTime() + "_" + CodecUtils.getRandomNumber();
        try {
            File fileStorage = localFileStorage(category, fileName, org.bouncycastle.util.encoders.Base64.decode(file), contentType);
            String fileAbsolutePath = fileStorage.getAbsolutePath();
            String link = CommonUtils.generateLink(httpServletRequest, fileAbsolutePath, StorageType.FILE_SYSTEM);
            respReturn.put("type", StorageType.FILE_SYSTEM);
            respReturn.put("status", Status.Success);
            respReturn.put("message", link);
        } catch (Exception e) {

            respReturn.put("status", Status.Failure);
            respReturn.put("error", e.getMessage());
        }
        return respReturn;
    }

    public static File localFileStorage(String category, String fileName, byte[] data, String contentType) throws IOException {

        String today = DateTimeUtils.getCurrentDateyyyyMMdd();
        if (!fileName.contains(".")) {
            try {
                FileType fileType = FileType.valueOf(category.toLowerCase());

                switch (fileType) {
                    case docs:
                        fileName = fileName + ".txt";
                        break;
                    case pdfs:
                        fileName = fileName + ".pdf";
                        break;
                    case images:
                        fileName = fileName + ".png";
                        break;
                    case videos:
                        fileName = fileName + ".mp4";
                        break;
                    case xml:
                        fileName = fileName + ".xml";
                        break;
                    default:
                        fileName = fileName + ".txt";
                        break;
                }
            } catch (IllegalArgumentException e) {
                String extension = getExtensionFromContentType(contentType);
                fileName = fileName + extension;

            }
        }

        File categoryFolder = new File(AppProperties.masProps().getBASE_PATH_KYC() + File.separator + "uploads", category);
        if (!categoryFolder.exists() && !categoryFolder.mkdirs()) {
            throw new IOException("Failed to create category folder: " + categoryFolder.getAbsolutePath());
        }

        File dateFolder = new File(categoryFolder, today);
        if (!dateFolder.exists() && !dateFolder.mkdirs()) {
            throw new IOException("Failed to create date folder: " + dateFolder.getAbsolutePath());
        }

        File file = new File(dateFolder, fileName);
        int count = 1;
        while (file.exists()) {
            String nameWithoutExt = fileName;
            String ext = "";
            int dotIndex = fileName.lastIndexOf(".");
            if (dotIndex > 0) {
                nameWithoutExt = fileName.substring(0, dotIndex);
                ext = fileName.substring(dotIndex);
            }
            file = new File(dateFolder, nameWithoutExt + "(" + count + ")" + ext);
            count++;
        }
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        }
        return file;
    }

    private static String getExtensionFromContentType(String contentType) {
        if (contentType == null) {
            return ".txt";
        }
        return switch (contentType.toLowerCase()) {
            case "application/pdf" -> ".pdf";
            case "text/plain" -> ".txt";
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            case "video/mp4" -> ".mp4";
            case "application/json" -> ".json";
            default -> {
                if (contentType.contains("/")) {
                    yield "." + contentType.substring(contentType.lastIndexOf("/") + 1);
                }
                yield ".txt";
            }
        };
    }

    public static void addFileDetailToJson(InternalJson finalJson, String type, String identifier, String displayName,
                                           String value, String expiryDate, String frontId, String backId, String videoCode, String identifierData, String identifierExpDate) {
        String currentTime = DateTimeUtils.getIstTimeStamp();
        List<InternalJson.FileObject> fileDetails = finalJson.getFileDetails();

        // Define all proof-of-identity identifiers
        List<String> proofOfIdentityIdentifiers = Arrays.asList("passport", "nic_proof", "identity_card", "driving_license", "voters", "aadhaar");

        // Check if document verification status is 0 (not yet verified)
        int documentVerificationStatus = 0;
        try {
            InternalJson.VerificationDetails.CommonVerifyDetails documentVerification = finalJson.getVerificationDetails().getDocument();
            if (documentVerification != null) {
                documentVerificationStatus = documentVerification.getStatus();
            }
        } catch (Exception e) {
            // Default to 0 if verification details not found
            documentVerificationStatus = 0;
        }

        // If document verification status is 0, override existing record instead of creating history
        if (documentVerificationStatus == 0) {
            // Find and override the existing active record
            boolean recordFound = false;
            for (InternalJson.FileObject existing : fileDetails) {
                if ("1".equals(existing.getIsActiveStatus())) {
                    // Check if this is the record to override
                    boolean shouldOverride = false;

                    if (proofOfIdentityIdentifiers.contains(identifier) && proofOfIdentityIdentifiers.contains(existing.getIdentifier())) {
                        shouldOverride = true;
                    } else if (identifier.equals(existing.getIdentifier())) {
                        shouldOverride = true;
                    }

                    if (shouldOverride) {
                        // Override the existing record
                        existing.setType(type != null ? type : "");
                        existing.setIdentifier(identifier != null ? identifier : "");
                        existing.setDisplayName(displayName != null ? displayName : "");
                        existing.setValue(value != null ? value : "");
                        existing.setExpiryDate(expiryDate != null ? expiryDate : "");
                        existing.setFrontID(frontId != null ? frontId : "");
                        existing.setBackID(backId != null ? backId : "");
                        existing.setIdentifierData(identifierData != null ? identifierData : "");
                        existing.setIdentifierExpDate(identifierExpDate != null ? identifierExpDate : "");
                        existing.setCreatedDate(currentTime);

                        // Only set videoCode for video_recording identifier
                        if ("video_recording".equals(identifier) && videoCode != null) {
                            existing.setVideoCode(videoCode);
                        }

                        recordFound = true;
                        break;
                    }
                }
            }

            // If no existing record found, create a new one
            if (!recordFound) {
                InternalJson.FileObject newFile = new InternalJson.FileObject();
                newFile.setType(type != null ? type : "");
                newFile.setIdentifier(identifier != null ? identifier : "");
                newFile.setDisplayName(displayName != null ? displayName : "");
                newFile.setStorageType(StorageType.FILE_SYSTEM.name());
                newFile.setValue(value != null ? value : "");
                newFile.setIsActiveStatus("1");
                newFile.setCreatedDate(currentTime);
                newFile.setExpiryDate(expiryDate != null ? expiryDate : "");
                newFile.setFrontID(frontId != null ? frontId : "");
                newFile.setBackID(backId != null ? backId : "");
                newFile.setIdentifierData(identifierData != null ? identifierData : "");
                newFile.setIdentifierExpDate(identifierExpDate != null ? identifierExpDate : "");
                newFile.setDiscrepancyReason("");
                newFile.setApprovalTime("");
                newFile.setDiscrepancyTime("");
                newFile.setReviewedBy("");
                newFile.setRollbackReason("");

                if ("video_recording".equals(identifier) && videoCode != null) {
                    newFile.setVideoCode(videoCode);
                }

                finalJson.addFileDetail(newFile);
            }
        } else {
            // Document is verified (status != 0), so create history by deactivating old records
            for (InternalJson.FileObject existing : fileDetails) {
                if ("1".equals(existing.getIsActiveStatus())) {
                    // If we're adding a proof-of-identity document, deactivate all other proof-of-identity documents
                    if (proofOfIdentityIdentifiers.contains(identifier) && proofOfIdentityIdentifiers.contains(existing.getIdentifier())) {
                        existing.setIsActiveStatus("0");
                    }
                    // Or if it's the same identifier (for non-proof-of-identity documents like video_recording)
                    else if (identifier.equals(existing.getIdentifier())) {
                        existing.setIsActiveStatus("0");
                    }
                }
            }

            // Always create a new record with the new data
            InternalJson.FileObject newFile = new InternalJson.FileObject();
            newFile.setType(type != null ? type : "");
            newFile.setIdentifier(identifier != null ? identifier : "");
            newFile.setDisplayName(displayName != null ? displayName : "");
            newFile.setStorageType(StorageType.FILE_SYSTEM.name());
            newFile.setValue(value != null ? value : "");
            newFile.setIsActiveStatus("1");
            newFile.setCreatedDate(currentTime);
            newFile.setExpiryDate(expiryDate != null ? expiryDate : "");
            newFile.setFrontID(frontId != null ? frontId : "");
            newFile.setBackID(backId != null ? backId : "");
            newFile.setIdentifierData(identifierData != null ? identifierData : "");
            newFile.setIdentifierExpDate(identifierExpDate != null ? identifierExpDate : "");
            newFile.setDiscrepancyReason("");
            newFile.setApprovalTime("");
            newFile.setDiscrepancyTime("");
            newFile.setReviewedBy("");
            newFile.setRollbackReason("");

            // Only set videoCode for video_recording identifier
            if ("video_recording".equals(identifier) && videoCode != null) {
                newFile.setVideoCode(videoCode);
            }

            finalJson.addFileDetail(newFile);
        }
    }

}