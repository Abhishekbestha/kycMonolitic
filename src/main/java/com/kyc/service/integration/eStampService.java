package com.kyc.service.integration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.BadPdfFormatException;
import com.itextpdf.text.pdf.PdfCopy;
import com.itextpdf.text.pdf.PdfReader;
import com.kyc.model.estamp.*;
import com.kyc.core.utils.ApiClient;
import lombok.Data;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

@Data
public class eStampService {

    private String response;
    private boolean status;
    private int errorCode;
    private String redirectUrl;
    private String messages;
    private String pdf;
    private int totalStampPdfPages;

    public static eStampService serviceReturn(InputBuilder inputs, String appName, String secretKey, String authUrl, String stampingUrl) {
        return serviceReturnPrivate(inputs, appName, secretKey, authUrl, stampingUrl, "", 0, false, "", "");
    }

    public static eStampService serviceReturn(InputBuilder inputs, String appName, String secretKey, String authUrl, String stampingUrl, String proxyIP, int proxyPort, boolean proxyreq, String proxyUsername, String proxyPassword) {
        return serviceReturnPrivate(inputs, appName, secretKey, authUrl, stampingUrl, proxyIP, proxyPort, proxyreq, proxyUsername, proxyPassword);
    }

    private static eStampService serviceReturnPrivate(InputBuilder inputs, String appName, String secretKey, String authUrl, String stampingUrl, String proxyIP, int proxyPort, boolean proxyreq, String proxyUsername, String proxyPassword) {
        eStampService eStampService = new eStampService();
        try {
            if (inputs.getStampingType() == null || inputs.getStampingType().toString().isEmpty()) {
                eStampService.setStatus(false);
                eStampService.setMessages("StampingType cannot be empty.");
                return eStampService;
            }
            Gson gson = new Gson();
            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("AppName", appName);
            jsonObject.addProperty("SecretKey", secretKey);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authResp = ApiClient.performApiCall(authUrl, jsonObject.toString(), headers, HttpMethod.POST, String.class);
            if (!authResp.isEmpty()) {
                AuthorizeAppResponse authorizeAppResponse = gson.fromJson(authResp, AuthorizeAppResponse.class);
                if (authorizeAppResponse.getIsSuccess().equalsIgnoreCase("false")) {
                    eStampService.setStatus(false);
                    eStampService.setMessages(authorizeAppResponse.getMessages().get(0));
                    return eStampService;
                }
                String authToken = authorizeAppResponse.getResponse().getAuthToken();
//                ApiHeaders apiHeaders = new ApiHeaders();
//                apiHeaders.setAuthorization(authToken);
                headers.set("Authorization", authToken);
                String stampingReq = gson.toJson(inputs);
                String stampingResp = ApiClient.performApiCall(stampingUrl, stampingReq, headers, HttpMethod.POST, String.class);

                switch (inputs.getStampingType().toString()) {
                    case "FetchStampFile":
                        EStampingFetchResponse eStampingFetchResponse = gson.fromJson(stampingResp, EStampingFetchResponse.class);
                        if (!eStampingFetchResponse.isIsSuccess()) {
                            eStampService.setStatus(false);
                            eStampService.setMessages(eStampingFetchResponse.getMessages().get(0));
                        } else {
                            File tempPdf1 = decodeBase64ToFile(eStampingFetchResponse.getResponse(), "tempPdf1.pdf");
                            File tempPdf2 = decodeBase64ToFile(inputs.getPdfBase64(), "tempPdf2.pdf");
                            Map<String, Object> map = mergePDFsToBase64(tempPdf1.getAbsolutePath(), tempPdf2.getAbsolutePath());
                            tempPdf1.delete();
                            tempPdf2.delete();
                            eStampService.setStatus(eStampingFetchResponse.isIsSuccess());
                            eStampService.setRedirectUrl(eStampingFetchResponse.getResponse());
                            eStampService.setMessages(eStampingFetchResponse.getMessages().get(0));
                            eStampService.setResponse(stampingResp);
                            eStampService.setErrorCode(eStampingFetchResponse.getErrorCode());
                            eStampService.setPdf(map.get("finalPdf").toString());
                            eStampService.setTotalStampPdfPages((Integer) map.get("totalPages"));
                        }
                        break;
                    case "Online": {
                        EStampingOnlineResponse eStampingOnlineResponse = gson.fromJson(stampingResp, EStampingOnlineResponse.class);
                        if (eStampingOnlineResponse.isIsSuccess()) {
                            eStampService.setStatus(true);
                            eStampService.setMessages(eStampingOnlineResponse.getResponse().getURL());
                        } else {
                            eStampService.setStatus(false);
                            eStampService.setMessages(eStampingOnlineResponse.getMessages().get(0));
                        }
                        break;
                    }
                    case "Offline": {
                        EStampingOfflineResponse eStampingOfflineResponse = gson.fromJson(stampingResp, EStampingOfflineResponse.class);
                        if (eStampingOfflineResponse.isIsSuccess()) {
                            eStampService.setStatus(true);
                            eStampService.setMessages(eStampingOfflineResponse.getResponse().getURL());
                        } else {
                            eStampService.setStatus(false);
                            eStampService.setMessages(eStampingOfflineResponse.getMessages().get(0));
                        }
                        break;
                    }
                    default: {
                        eStampService.setStatus(false);
                        eStampService.setMessages("Invalid Stamping type.");
                        break;
                    }
                }
            }
        } catch (Exception e) {
            eStampService.setResponse(e.getLocalizedMessage());
            eStampService.setStatus(false);
        }
        return eStampService;
    }

    public static List<SignatureSetting> createSignatureSettings(SignatureSetting... settings) {
        return Arrays.asList(settings);
    }

    public static List<ControlDetail> createControlDetails(ControlDetail... controls) {
        return Arrays.asList(controls);
    }

    public static List<DocumentDetail> createDocumentDetails(String pdfBase64, List<ControlDetail> controlDetails) {
        return List.of(
                new DocumentDetail(0, "test.pdf", pdfBase64, controlDetails)
        );
    }

    private static File decodeBase64ToFile(String base64Pdf, String fileName) throws IOException {
        byte[] pdfBytes = Base64.getDecoder().decode(base64Pdf);
        File tempFile = new File(fileName);
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(pdfBytes);
        }
        return tempFile;
    }

    private static Map<String, Object> mergePDFsToBase64(String pdf1Path, String pdf2Path) throws Exception {
        Map<String, Object> map = new HashMap<>();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, outputStream);
        document.open();

        PdfReader reader1 = new PdfReader(pdf1Path);
        int totalPages = reader1.getNumberOfPages();
        addPages(copy, reader1);
        reader1.close();

        PdfReader reader2 = new PdfReader(pdf2Path);
        addPages(copy, reader2);
        reader2.close();

        document.close();

        byte[] mergedPdfBytes = outputStream.toByteArray();
        String finalPdf = Base64.getEncoder().encodeToString(mergedPdfBytes);
        map.put("finalPdf", finalPdf);
        map.put("totalPages", totalPages);
        return map;
    }

    private static void addPages(PdfCopy copy, PdfReader reader) throws IOException, BadPdfFormatException {
        int numberOfPages = reader.getNumberOfPages();
        for (int i = 1; i <= numberOfPages; i++) {
            copy.addPage(copy.getImportedPage(reader, i));
        }
    }

}
