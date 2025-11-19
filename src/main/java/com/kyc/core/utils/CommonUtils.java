package com.kyc.core.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.kyc.core.config.AppProperties;
import com.kyc.core.enums.StorageType;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.tika.Tika;
import org.bouncycastle.util.encoders.Base64;
import org.springframework.core.io.ClassPathResource;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommonUtils {

    public static void errorStackTrace(String moduleName, Exception ex) {
        StringWriter errors = new StringWriter();
        ex.printStackTrace(new PrintWriter(errors));
    }

    public static String getClientIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    public static String generateOTP() {
        int otpLength = 6;
        String otp = "";
        Random rand = new Random();
        int position;
        String allowedCharacters = "0123456789";
        for (int i = 0; i < otpLength; i++) {
            position = rand.nextInt(allowedCharacters.length());
            otp += allowedCharacters.charAt(position);
        }
        return otp;
    }

    public static String videoGenerateOtp() {
        Random random = new Random();

        int first = random.nextInt(10);
        int second = random.nextInt(10);
        int third = random.nextInt(10);

        return first + "-" + second + "-" + third;
    }

    public static String maskMobile(String input) {
        if (input != null && !input.isEmpty()) {
            int length = input.length();
            StringBuilder maskedPart = new StringBuilder();
            for (int i = 0; i < length - 4; i++) {
                maskedPart.append("*");
            }
            return maskedPart.toString() + input.substring(length - 4);
        }
        return input;
    }

    public static String maskEmail(String input) {
        if (input != null && !input.isEmpty()) {
            String pattern = "(?<=[\\w]{1})[\\w-.+%]*(?=[\\w]{1}@)";
            Pattern regexPattern = Pattern.compile(pattern);
            Matcher matcher = regexPattern.matcher(input);
            StringBuilder maskedEmail = new StringBuilder();
            int lastMatchEnd = 0;
            while (matcher.find()) {
                maskedEmail.append(input, lastMatchEnd, matcher.start());
                for (int i = 0; i < matcher.group().length(); i++) {
                    maskedEmail.append("*");
                }
                lastMatchEnd = matcher.end();
            }
            maskedEmail.append(input.substring(lastMatchEnd));
            return maskedEmail.toString();
        }
        return input;
    }

    public static String loadHtmlTemplate(String fileName) {
        StringBuilder htmlContent = new StringBuilder();
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            Files.lines(Paths.get(resource.getURI())).forEach(line -> htmlContent.append(line).append("\n"));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return htmlContent.toString();
    }

    public static String loadPdfTemplate(String fileName) {
        byte[] pdfBytes = new byte[0];
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            pdfBytes = Files.readAllBytes(Paths.get(resource.getURI()));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return Base64.toBase64String(pdfBytes);
    }

    public static byte[] inputStreamToByteArray(InputStream input) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024];
        while ((nRead = input.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toByteArray();
    }

    public static String extractVideoExtension(String data) {
        String prefix = "data:video/";
        if (data.startsWith(prefix)) {
            int startIndex = prefix.length();
            int endIndex = data.indexOf(";base64,", startIndex);
            if (endIndex > -1) {
                return data.substring(startIndex, endIndex);
            }
        }
        return "";
    }

    public static String extractBase64Content(String data) {
        return data.replaceFirst("^data:[^;]+;base64,", "");
    }

    public static String safeString(Object value) {
        return value == null ? "" : value.toString();
    }

    public static int safeParseInt(String value) {
        return (value != null && !value.trim().isEmpty()) ? Integer.parseInt(value) : 0;
    }

    public static int safeParseLongToInt(Long value) {
        return (value != null) ? Math.toIntExact(value) : 0;
    }

    public static double safeParseDouble(String value) {
        try {
            return (value != null && !value.trim().isEmpty()) ? Double.parseDouble(value.trim()) : 0.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static boolean safeParseBoolean(String value) {
        if (value == null) return false;
        value = value.trim().toLowerCase();
        return value.equals("true") || value.equals("1") || value.equals("yes") || value.equals("y");
    }

    public static Long safeParseLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }


    public static byte[] decodeBase64Image(String imgBase64) {
        try {
            /* REMOVE "data:image/png;base64," */
            if (imgBase64.startsWith("data:image")) {
                imgBase64 = imgBase64.substring(imgBase64.indexOf(",") + 1);
            }
            byte[] imageBytes = Base64.decode(imgBase64.trim());
            return imageBytes;
        } catch (IllegalArgumentException e) {
            System.out.println("Error decoding Base64 image: " + e.getMessage());
            return null;
        }
    }

    public static boolean isValidTxn(String txn) {
        boolean isValid = false;
        try {
            String regex = "^[a-zA-Z0-9]+$";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(txn);
            if (txn.length() <= 50) {
                if (matcher.matches()) {
                    isValid = true;
                }
            }
        } catch (Exception ex) {
            return isValid;
        }
        return isValid;
    }

    public static InputStream convertBase64ToInputStream(String base64Pdf) {
        byte[] pdfBytes = Base64.decode(base64Pdf);
        return new ByteArrayInputStream(pdfBytes);
    }

    public static String detectMimeType(byte[] fileBytes) {
        try {
            Tika tika = new Tika();
            String detectedType = tika.detect(fileBytes);

            // Common video MIME types that should be treated as MP4
            Set<String> videoTypes = Set.of(
                    "video/mp4",
                    "video/x-m4v",
                    "video/quicktime",
                    "video/mpeg4",
                    "application/mp4",
                    "application/x-matroska"
            );

            if (videoTypes.contains(detectedType) ||
                    detectedType.contains("mp4") ||
                    detectedType.contains("video/") ||
                    checkMP4Signature(fileBytes)) {
                return "video/mp4";
            }

            return detectedType;
        } catch (Exception e) {
            if (checkMP4Signature(fileBytes)) {
                return "video/mp4";
            }
            return "application/octet-stream";
        }
    }

    private static boolean checkMP4Signature(byte[] fileBytes) {
        if (fileBytes.length < 12) return false;
        try {
            String signature = new String(Arrays.copyOfRange(fileBytes, 4, 8), StandardCharsets.US_ASCII);
            if ("ftyp".equals(signature)) {
                // Check for common MP4 variants
                String variant = new String(Arrays.copyOfRange(fileBytes, 8, 12), StandardCharsets.US_ASCII);
                return variant.startsWith("mp4") ||
                        variant.startsWith("M4V") ||
                        variant.startsWith("isom") ||
                        variant.startsWith("iso2") ||
                        variant.startsWith("avc1");
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    public static String getFileExtension(String mimeType) {
        return switch (mimeType) {
            case "application/pdf" -> "pdf";
            case "image/jpeg" -> "jpg";
            case "video/mp4", "video/x-m4v", "video/quicktime", "video/mpeg4", "application/mp4",
                 "application/x-matroska" -> "mp4";
            default -> "bin";
        };
    }

    // ------------------------------ NEW --------------------------------------------------------------------------------

    public static String getSteps(List<String> fieldConfig, String mode, String searchValue) {
        // Case 1: If list is null or empty, return null
        if (fieldConfig == null || fieldConfig.isEmpty()) {
            return null;
        }
        int size = fieldConfig.size();
        // Case 2: If mode is "first", return the first element (searchValue is ignored)
        if ("first".equalsIgnoreCase(mode)) {
            return fieldConfig.get(0);
        }
        // Case 3: If mode is "last", return the last element (searchValue is ignored)
        if ("last".equalsIgnoreCase(mode)) {
            return fieldConfig.get(size - 1);
        }
        // Case 4: If only one element exists, return "final"
        if (size == 1) {
            return "final";
        }
        int index = fieldConfig.indexOf(searchValue);
        if (index == -1) {
            return null;
        }
        if ("next".equalsIgnoreCase(mode)) {
            if (index == size - 1) {
                return "final";
            }
            return fieldConfig.get(index + 1);
        }
        if ("prev".equalsIgnoreCase(mode)) {
            if (index == 0) {
                return null;
            }
            return fieldConfig.get(index - 1);
        }
        return null;
    }

    public static String generateEmailXParam(HttpServletRequest httpServletRequest, Object data, String ts) throws Exception {
        
        String dataToUrl = "value=" + data + "&ts=" + ts;
        String encryptFinalFilePath = CodecUtils.AesEncrypt(Base64.toBase64String(dataToUrl.getBytes()), AppProperties.masProps().getAES_KEY());
        String fileUrl = "";
        if (encryptFinalFilePath != null && !encryptFinalFilePath.isEmpty()) {
            fileUrl = AppProperties.masProps().getBASE_URL_KYC() + "/email-verification?x=" + Base64.toBase64String(encryptFinalFilePath.getBytes());
        }
        return fileUrl;
    }

    public static String generateLink(HttpServletRequest httpServletRequest, String data, StorageType type) throws Exception {
        
        String dataToUrl = "value=" + data + "&type=" + type.toString();
        String encryptFinalFilePath = CodecUtils.AesEncrypt(Base64.toBase64String(dataToUrl.getBytes()), AppProperties.masProps().getAES_KEY());
        String fileUrl = "";
        if (encryptFinalFilePath != null && !encryptFinalFilePath.isEmpty()) {
//            fileUrl = httpServletRequest.getScheme() + "://" + httpServletRequest.getServerName() + ":" + httpServletRequest.getServerPort() + httpServletRequest.getContextPath() + "/DocumentDownload?x=" + org.bouncycastle.util.encoders.Base64.toBase64String(encryptFinalFilePath.getBytes());
            fileUrl = Base64.toBase64String(encryptFinalFilePath.getBytes());
        }
        return fileUrl;
    }

    public static String getSafeJsonString(JsonObject jsonObject, String key) {
        if (jsonObject != null && jsonObject.has(key)) {
            JsonElement element = jsonObject.get(key);
            if (element != null && !element.isJsonNull()) {
                String value = element.getAsString().trim();
                if (!value.isEmpty()) {
                    return value;
                }
            }
        }
        return "";
    }

    public static boolean isValidPassport(String passport) {
        String passportRegex = "[A-Z]{1}[0-9]{7}";
        return Pattern.matches(passportRegex, passport);
    }

    public static boolean isValidVoterID(String voterId) {
        String voterIdRegex = "[A-Z]{3}[0-9]{7}";
        return Pattern.matches(voterIdRegex, voterId);
    }

    public static boolean isValidDrivingLicense(String license) {
        String licenseRegex = "[A-Z]{2}[0-9]{13}";
        return Pattern.matches(licenseRegex, license);
    }

    public static String toTitleCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // Split by underscore
        String[] words = input.split("_");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                // Capitalize first letter, lowercase rest
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        // Remove trailing space
        return result.toString().trim();
    }

    public static String formatDOB(String applicantDOB) {
        if (applicantDOB != null && applicantDOB.length() == 8) {
            return applicantDOB.substring(0, 2) + "-"
                    + applicantDOB.substring(2, 4) + "-"
                    + applicantDOB.substring(4, 8);
        } else {
            return applicantDOB != null ? applicantDOB : "";
        }
    }


}