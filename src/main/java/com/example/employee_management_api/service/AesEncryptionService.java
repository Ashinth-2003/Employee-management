
package com.example.employee_management_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class AesEncryptionService {

    private final SecretKeySpec secretKey;

    public AesEncryptionService(
            @Value("${aes.secret}") String encodedSecret) {

        byte[] keyBytes = Base64.getDecoder().decode(encodedSecret);

        if (keyBytes.length != 16) {
            throw new IllegalArgumentException(
                    "AES-128 key must be exactly 16 bytes"
            );
        }

        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    public String decrypt(String encryptedData, String iv)
            throws Exception {

        byte[] encryptedBytes =
                Base64.getDecoder().decode(encryptedData);

        byte[] ivBytes =
                Base64.getDecoder().decode(iv);

        if (ivBytes.length != 12) {
            throw new IllegalArgumentException(
                    "AES-GCM IV must be 12 bytes"
            );
        }

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(128, ivBytes);

        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(
                decryptedBytes,
                java.nio.charset.StandardCharsets.UTF_8
        );
    }
}
