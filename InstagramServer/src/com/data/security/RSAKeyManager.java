package com.data.security;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.security.spec.*;

public class RSAKeyManager {
    private static RSAKeyManager instance;
    private final KeyPair keyPair;

    private static final String PUBLIC_KEY_PATH = "rsa_public.key";
    private static final String PRIVATE_KEY_PATH = "rsa_private.key";

    private RSAKeyManager() throws Exception {
        if (Files.exists(Paths.get(PUBLIC_KEY_PATH)) && Files.exists(Paths.get(PRIVATE_KEY_PATH))) {
            this.keyPair = loadKeyPair(PUBLIC_KEY_PATH, PRIVATE_KEY_PATH);
            System.out.println("🔐 Loaded RSA KeyPair from file");
        } else {
            this.keyPair = generateKeyPair();
            saveKeyPair(this.keyPair, PUBLIC_KEY_PATH, PRIVATE_KEY_PATH);
            System.out.println("🆕 Generated and saved RSA KeyPair");
        }
    }

    public static RSAKeyManager getInstance() throws Exception {
        if (instance == null) {
            instance = new RSAKeyManager();
        }
        return instance;
    }

    public PublicKey getPublicKey() {
        return keyPair.getPublic();
    }

    public PrivateKey getPrivateKey() {
        return keyPair.getPrivate();
    }

    private KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private void saveKeyPair(KeyPair keyPair, String pubPath, String privPath) throws Exception {
        Files.write(Paths.get(pubPath), keyPair.getPublic().getEncoded());
        Files.write(Paths.get(privPath), keyPair.getPrivate().getEncoded());
    }

    private KeyPair loadKeyPair(String pubPath, String privPath) throws Exception {
        byte[] pubBytes = Files.readAllBytes(Paths.get(pubPath));
        byte[] privBytes = Files.readAllBytes(Paths.get(privPath));

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        X509EncodedKeySpec pubSpec = new X509EncodedKeySpec(pubBytes);
        PKCS8EncodedKeySpec privSpec = new PKCS8EncodedKeySpec(privBytes);

        PublicKey pubKey = keyFactory.generatePublic(pubSpec);
        PrivateKey privKey = keyFactory.generatePrivate(privSpec);

        return new KeyPair(pubKey, privKey);
    }
}
