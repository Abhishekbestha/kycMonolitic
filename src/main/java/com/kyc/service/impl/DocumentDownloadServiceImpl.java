package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.model.api.WebResponse;
import com.kyc.service.sql.MassProperties;
import com.kyc.utils.CodecUtils;
import com.kyc.utils.CommonUtils;
import com.kyc.utils.logs.LoggerFactory;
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

    public static ResponseEntity<?> documentDownload(String token, HttpServletRequest httpServletRequest, LoggerFactory<?> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        String type, value;
        HttpHeaders headers = new HttpHeaders();
        try {
            MassProperties massProperties = MassProperties.getConfigurations();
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
            String decodePath = CodecUtils.AesDecrypt(token, massProperties.getAES_KEY());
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

}
