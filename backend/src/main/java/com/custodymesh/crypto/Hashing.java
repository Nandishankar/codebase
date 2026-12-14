package com.custodymesh.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 hashing using the JDK cryptographic API.
 * Returns lowercase hexadecimal digest.
 */
public final class Hashing {

    private static final String ALGORITHM = "SHA-256";

    private Hashing() {
    }

    /**
     * Compute SHA-256 hash of UTF-8 encoded input string.
     *
     * @param input input text
     * @return lowercase hex digest
     */
    public static String sha256Hex(String input) {
        return sha256Hex(input.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Compute SHA-256 hash of raw bytes.
     *
     * @param data input bytes
     * @return lowercase hex digest
     */
    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(data);
            return toHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
