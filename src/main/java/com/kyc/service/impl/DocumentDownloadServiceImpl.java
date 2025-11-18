package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.core.config.AppProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.model.api.WebResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class DocumentDownloadServiceImpl {

    public static ResponseEntity<?> documentDownload(String token, HttpServletRequest httpServletRequest, Logger<Class<?>> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String type, value;
        HttpHeaders headers = new HttpHeaders();
        try {

            /* SESSION CHECK */
            HttpSession session = httpServletRequest.getSession(false);
            if (session == null) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            if (token.isEmpty()) {
                response.setStatus(false);
                response.setMessage("token cannot be empty.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            String urlDecodedStr = CodecUtils.urlDecodeIfEncoded(token);
            token = new String(Base64.getDecoder().decode(urlDecodedStr.getBytes(StandardCharsets.UTF_8)));
            String decodePath = CodecUtils.AesDecrypt(token, AppProperties.masProps().getAES_KEY());
            assert decodePath != null;
            if (decodePath.isEmpty()) {
                response.setStatus(false);
                response.setMessage("decodePath is empty.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            decodePath = new String(Base64.getDecoder().decode(decodePath));
            String[] pairs = decodePath.split("&");
            Map<String, String> queryMap = new HashMap<>();
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                queryMap.put(keyValue[0], keyValue.length > 1 ? keyValue[1] : "");
            }
            value = queryMap.get("value");
            type = queryMap.get("type");
            /* HEADERS FOR STREAM */

            Path path = Paths.get(value);
            byte[] fileBytes = Files.readAllBytes(path);
            String mimeType = CommonUtils.detectMimeType(fileBytes);
            if (mimeType.contains("video/") ||
                    mimeType.contains("mp4") ||
                    mimeType.equals("application/x-matroska")) {
                mimeType = "video/mp4";
                headers.add("Accept-Ranges", "bytes");
            }
            headers.setContentType(MediaType.parseMediaType(mimeType));
            headers.setContentDisposition(ContentDisposition.builder("inline")
                    .filename("document." + CommonUtils.getFileExtension(mimeType))
                    .build());
            headers.add("Cache-Control", "no-cache");
            mimeType = Files.probeContentType(path);
            ByteArrayResource resource = new ByteArrayResource(fileBytes);
            return ResponseEntity.ok().headers(headers).contentType(MediaType.parseMediaType(mimeType)).contentLength(fileBytes.length).body(resource);
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-002");
            response.setMessage("Contact Admin Support");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
        }
    }

    public static ResponseEntity<?> getImageBytes(String authorization, String imageUrl) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String value;
        try {
            // Validate authorization token
            if (authorization == null || authorization.isEmpty()) {
                response.setStatus(false);
                response.setErrorCode("ERR-AUTH-001");
                response.setMessage("Authorization token cannot be empty.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(gson.toJson(response));
            }

            // Validate image URL parameter
            if (imageUrl == null || imageUrl.isEmpty()) {
                response.setStatus(false);
                response.setErrorCode("ERR-PARAM-001");
                response.setMessage("Image URL parameter cannot be empty.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(gson.toJson(response));
            }

            // Decode the image URL
            String urlDecodedStr = CodecUtils.urlDecodeIfEncoded(imageUrl);
            String encodedPath = new String(Base64.getDecoder().decode(urlDecodedStr.getBytes(StandardCharsets.UTF_8)));
            String decodePath = CodecUtils.AesDecrypt(encodedPath, AppProperties.masProps().getAES_KEY());

            if (decodePath == null || decodePath.isEmpty()) {
                response.setStatus(false);
                response.setErrorCode("ERR-DECRYPT-001");
                response.setMessage("Failed to decrypt image path.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(gson.toJson(response));
            }

            // Parse the decoded path
            decodePath = new String(Base64.getDecoder().decode(decodePath));
            String[] pairs = decodePath.split("&");
            Map<String, String> queryMap = new HashMap<>();
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                queryMap.put(keyValue[0], keyValue.length > 1 ? keyValue[1] : "");
            }

            value = queryMap.get("value");
            if (value == null || value.isEmpty()) {
                response.setStatus(false);
                response.setErrorCode("ERR-PATH-001");
                response.setMessage("Invalid file path.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(gson.toJson(response));
            }

            // Read the image file
            Path path = Paths.get(value);
            if (!Files.exists(path)) {
                response.setStatus(false);
                response.setErrorCode("ERR-FILE-001");
                response.setMessage("File not found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(gson.toJson(response));
            }

            byte[] imageBytes = Files.readAllBytes(path);

            // Detect MIME type
            String mimeType = CommonUtils.detectMimeType(imageBytes);
            if (mimeType == null || mimeType.isEmpty()) {
                mimeType = Files.probeContentType(path);
                if (mimeType == null) {
                    mimeType = "application/octet-stream"; // Default fallback
                }
            }

            // Set appropriate headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));
            headers.setContentLength(imageBytes.length);
            headers.setCacheControl("no-cache, no-store, must-revalidate");
            headers.setPragma("no-cache");
            headers.setExpires(0);

            // Return the image bytes
            return ResponseEntity.ok().headers(headers).body(imageBytes);
        } catch (IllegalArgumentException e) {
            response.setStatus(false);
            response.setErrorCode("ERR-DECODE-001");
            response.setMessage("Invalid encoding or decryption.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(gson.toJson(response));
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-INTERNAL-001");
            response.setMessage("Internal server error occurred.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(gson.toJson(response));
        }
    }

}
