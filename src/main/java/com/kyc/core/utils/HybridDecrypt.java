package com.kyc.core.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class HybridDecrypt {

    // 1. Load RSA private key
    public static PrivateKey loadPrivateKey(String base64PrivateKey) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        return KeyFactory.getInstance("RSA").generatePrivate(spec);
    }

    // 2. RSA Decrypt AES key (PKCS1)
    public static String rsaDecrypt(String encryptedAesKeyBase64, PrivateKey privateKey) throws Exception {
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedAesKeyBase64);
        byte[] decryptedBytes = rsaCipher.doFinal(encryptedBytes);
        return new String(decryptedBytes, StandardCharsets.UTF_8); // base64 string of AES key
    }

    // 3. AES Decrypt data
    public static String AesDecrypt(String base64CipherText, String base64Iv, String base64AesKey) throws Exception {
        byte[] aesKeyBytes = Base64.getDecoder().decode(base64AesKey); // 32 bytes
        SecretKeySpec aesKey = new SecretKeySpec(aesKeyBytes, "AES");

        byte[] iv = Base64.getDecoder().decode(base64Iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, ivSpec);

        byte[] cipherBytes = Base64.getDecoder().decode(base64CipherText);
        byte[] plainBytes = aesCipher.doFinal(cipherBytes);

        return new String(plainBytes, StandardCharsets.UTF_8);
    }
}
