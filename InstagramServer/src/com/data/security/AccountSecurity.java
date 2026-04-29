package com.data.security;

import java.security.*;
import java.util.Base64;

import javax.crypto.Cipher;

import org.mindrot.jbcrypt.BCrypt;

public class AccountSecurity {

    private static final String RSA = "RSA";

    // Tạo cặp khóa RSA (chạy 1 lần, lưu vào file/DB nếu muốn dùng lại)
    public static KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(RSA);
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    // Mã hóa email bằng Public Key
    public String encryptEmail(String email, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encryptedBytes = cipher.doFinal(email.getBytes());
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // Giải mã email bằng Private Key
    public String decryptEmail(String encryptedEmail, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedEmail));
        return new String(decryptedBytes);
    }

    // Băm mật khẩu
    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Kiểm tra mật khẩu
    public boolean verifyPassword(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
