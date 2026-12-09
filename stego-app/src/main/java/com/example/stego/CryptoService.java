package com.example.stego;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;


@Service
public class CryptoService {

    // @Value("${app.secret-key}")
    // private String secretKey;

    // public void checkKey(String password) {
    //     if (password == null || !secretKey.equals(password)) {
    //         throw new SecurityException("Incorrect secret key.");
    //     }
    // }

    public String encrypt(String message, String password) {
        // checkKey(password);
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Please enter a message to encrypt!");
        }
        return Base64.getEncoder().encodeToString(message.strip().getBytes(StandardCharsets.US_ASCII));
    }

    public String decrypt(String encrypted, String password) {
        // checkKey(password);
        if (encrypted == null || encrypted.isBlank()) {
            throw new IllegalArgumentException("Please enter an encrypted message to decrypt!");
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(encrypted.strip());
            return new String(bytes, StandardCharsets.US_ASCII);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Error during decryption: " + e.getMessage());
        }
    }
}
