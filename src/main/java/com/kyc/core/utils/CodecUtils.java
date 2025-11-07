package com.kyc.core.utils;

import com.kyc.core.config.ApiErrorProperties;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;

public class CodecUtils {

    public static int getRandomNumber() {
        Random rand = new Random();
        int n = rand.nextInt(90000) + 10000;
        return n;
    }

    public static String sha256(String base) {
        StringBuilder hexString = new StringBuilder();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(CodecUtils.class.getName(), ex);
        }
        return hexString.toString();
    }

    public static String emDecrypt(String ecryptedString) {
        try {
            byte[] message = Base64.decode(ecryptedString);
            final MessageDigest md = MessageDigest.getInstance("md5");
            final byte[] digestOfPassword = md.digest("%#$%$^".getBytes(StandardCharsets.UTF_8));
            final byte[] keyBytes = Arrays.copyOf(digestOfPassword, 24);
            for (int j = 0, k = 16; j < 8; ) {
                keyBytes[k++] = keyBytes[j++];
            }
            final SecretKey key = new SecretKeySpec(keyBytes, "DESede");
            byte[] IV = {(byte) 240, (byte) 3, (byte) 45, (byte) 29, (byte) 0, (byte) 76, (byte) 173, (byte) 59};
            final IvParameterSpec iv = new IvParameterSpec(IV);
            final Cipher decipher = Cipher.getInstance("DESede/CBC/NoPadding");
            decipher.init(Cipher.DECRYPT_MODE, key, iv);
            final byte[] plainText = decipher.doFinal(message);

            return new String(plainText);
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(CodecUtils.class.getName(), ex);
            return null;
        }
    }

    public static String AesEncryptUsingCbc(String value, String Key) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            PBEKeySpec pbeKeySpec = new PBEKeySpec(Key.toCharArray(), new byte[]{0x49, 0x76, 0x61, 0x6e, 0x20, 0x4d, 0x65, 0x64, 0x76, 0x65, 0x64, 0x65, 0x76}, 1000, 384);
            java.security.Key secretKey = factory.generateSecret(pbeKeySpec);

            byte[] key1 = new byte[32];
            byte[] iv = new byte[16];

            System.arraycopy(secretKey.getEncoded(), 0, key1, 0, 32);
            System.arraycopy(secretKey.getEncoded(), 32, iv, 0, 16);

            IvParameterSpec iv1 = new IvParameterSpec(iv);
            SecretKeySpec skeySpec = new SecretKeySpec(key1, "AES");
            AlgorithmParameterSpec ivSpec = new IvParameterSpec(iv);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivSpec);

            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            String encrypteddata = new String(Base64.encode(encrypted));
            return encrypteddata;
        } catch (Exception ex) {
            return null;
        }
    }

    public static String AesDecryptUsingCbc(String encrypted, String Key) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            PBEKeySpec pbeKeySpec = new PBEKeySpec(Key.toCharArray(), new byte[]{0x49, 0x76, 0x61, 0x6e, 0x20, 0x4d, 0x65, 0x64, 0x76, 0x65, 0x64, 0x65, 0x76}, 1000, 384);

            Key secretKey = factory.generateSecret(pbeKeySpec);
            byte[] key1 = new byte[32];
            byte[] iv = new byte[16];
            System.arraycopy(secretKey.getEncoded(), 0, key1, 0, 32);
            System.arraycopy(secretKey.getEncoded(), 32, iv, 0, 16);

            IvParameterSpec iv1 = new IvParameterSpec(iv);
            SecretKeySpec skeySpec = new SecretKeySpec(key1, "AES");
            AlgorithmParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivSpec);
            byte[] data = Base64.decode(encrypted);
            byte[] original = cipher.doFinal(data);
            String base = new String(Base64.encode(original));
            String val = String.valueOf(original);
            return new String(original);
        } catch (Exception ex) {
            return null;
        }
    }

    public static String AesEncrypt(String value, String Key) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            PBEKeySpec pbeKeySpec = new PBEKeySpec(Key.toCharArray(), new byte[]{0x49, 0x76, 0x61, 0x6e, 0x20, 0x4d, 0x65, 0x64, 0x76, 0x65, 0x64, 0x65, 0x76}, 1000, 384);
            java.security.Key secretKey = factory.generateSecret(pbeKeySpec);

            byte[] key1 = new byte[32];
            byte[] iv = new byte[12]; // GCM recommends 12-byte IV

            System.arraycopy(secretKey.getEncoded(), 0, key1, 0, 32);
            System.arraycopy(secretKey.getEncoded(), 32, iv, 0, iv.length);

            SecretKeySpec skeySpec = new SecretKeySpec(key1, "AES");
            GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv); // correct
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, gcmSpec);


            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            String encrypteddata = new String(Base64.encode(encrypted));
            return encrypteddata;
        } catch (Exception ex) {
            return null;
        }
    }

    public static String AesDecrypt(String encrypted, String Key) throws Exception {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            PBEKeySpec pbeKeySpec = new PBEKeySpec(Key.toCharArray(), new byte[]{0x49, 0x76, 0x61, 0x6e, 0x20, 0x4d, 0x65, 0x64, 0x76, 0x65, 0x64, 0x65, 0x76}, 1000, 384);

            byte[] fullKey = factory.generateSecret(pbeKeySpec).getEncoded();

            // 2. Split key and IV
            byte[] key1 = new byte[32];
            byte[] iv = new byte[12]; // GCM recommends 12-byte IV
            System.arraycopy(fullKey, 0, key1, 0, 32);
            System.arraycopy(fullKey, 32, iv, 0, iv.length);

            SecretKeySpec skeySpec = new SecretKeySpec(key1, "AES");
            GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, gcmSpec);

            // Decode using BouncyCastle Base64
            byte[] data = org.bouncycastle.util.encoders.Base64.decode(encrypted);
            // Decrypt
            byte[] original = cipher.doFinal(data);
            // Convert bytes to string and return
            return new String(original, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return null;
        }
    }

    public static String generateNumericTxnID(int size) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String numericID = uuid.replaceAll("[^0-9]", "");
        if (numericID.length() > size) {
            numericID = numericID.substring(0, size);
        }
        return numericID;
    }

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String urlDecodeIfEncoded(String input) {
        if (input == null || input.isEmpty()) return input;

        // Check if string contains URL-encoded patterns like %20, %3A, etc.
        if (Pattern.compile("%[0-9a-fA-F]{2}").matcher(input).find()) {
            try {
                return URLDecoder.decode(input, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                return input;
            }
        }
        return input;
    }

    public static <T> T unmarshalXml(String xml, Class<T> clazz) throws ApiErrorProperties {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(clazz);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            StringReader reader = new StringReader(xml);
            return (T) unmarshaller.unmarshal(reader);
        } catch (JAXBException e) {
            throw new ApiErrorProperties("API-001", "Invalid XML format: " + e.getMessage());
        }
    }

    public static String marshalXml(Object obj) {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(obj.getClass());
            Marshaller marshaller = jaxbContext.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

            StringWriter writer = new StringWriter();
            marshaller.marshal(obj, writer);
            return writer.toString();
        } catch (JAXBException e) {
            return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><BankKYCResponse status=\"0\" errorCode=\"API-999\" errorMessage=\"Error generating response\"/>";
        }
    }

}
