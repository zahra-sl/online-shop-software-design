package org.example.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHash {

    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final String salt;
    private final String hash;

    private PasswordHash(String salt, String hash) {
        this.salt = salt;
        this.hash = hash;
    }

    public static PasswordHash fromPlainText(String plainText) {
        Validation.requireNonBlank(plainText, "Password");
        byte[] saltBytes = new byte[SALT_BYTES];
        RANDOM.nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        return new PasswordHash(salt, hashWithSalt(plainText, salt));
    }

    public boolean matches(String plainText) {
        return hash.equals(hashWithSalt(plainText, salt));
    }

    @Override
    public String toString() {
        return "PasswordHash[hidden]";
    }

    private static String hashWithSalt(String plainText, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hashed = digest.digest((salt + plainText).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ALGORITHM + " is not available", e);
        }
    }
}
