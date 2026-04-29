package com.data.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import org.apache.tomcat.util.codec.binary.Base64;

public class MessageEncryption {
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String AES_KEY = "YourSecretKey123"; // 16 bytes (128-bit)

    // Mã hóa tin nhắn
    public static String encryptMessage(String message) throws Exception {
        // Kiểm tra độ dài khóa hợp lệ
        if (AES_KEY.length() != 16 && AES_KEY.length() != 24 && AES_KEY.length() != 32) {
            throw new IllegalArgumentException("Invalid AES key length: " + AES_KEY.length());
        }

        // Tạo khóa và IV
        SecretKeySpec secretKeySpec = new SecretKeySpec(AES_KEY.getBytes(), "AES");
        byte[] iv = new byte[16]; // 16 bytes cho AES
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        // Mã hóa
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);
        byte[] encryptedBytes = cipher.doFinal(message.getBytes());

        // Ghép IV + ciphertext rồi mã hóa base64
        byte[] ivAndEncrypted = new byte[iv.length + encryptedBytes.length];
        System.arraycopy(iv, 0, ivAndEncrypted, 0, iv.length);
        System.arraycopy(encryptedBytes, 0, ivAndEncrypted, iv.length, encryptedBytes.length);

        return Base64.encodeBase64String(ivAndEncrypted);
    }

    // Giải mã tin nhắn
    public static String decryptMessage(String encryptedMessage) throws Exception {
        byte[] ivAndEncrypted = Base64.decodeBase64(encryptedMessage);

        // Tách IV và ciphertext
        byte[] iv = new byte[16];
        byte[] encryptedBytes = new byte[ivAndEncrypted.length - 16];
        System.arraycopy(ivAndEncrypted, 0, iv, 0, 16);
        System.arraycopy(ivAndEncrypted, 16, encryptedBytes, 0, encryptedBytes.length);

        SecretKeySpec secretKeySpec = new SecretKeySpec(AES_KEY.getBytes(), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
