package com.custodymesh.auth;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Argon2id password hashing per FR-01.
 * Serialized format: $argon2id$v=19$m=<memory>,t=<iterations>,p=<parallelism>$<salt>$<hash>
 */
public final class Argon2idPasswordEncoder {

    private static final int MEMORY_KIB = 65536;
    private static final int ITERATIONS = 3;
    private static final int PARALLELISM = 4;
    private static final int SALT_LEN = 16;
    private static final int HASH_LEN = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Argon2idPasswordEncoder() {
    }

    public static String encode(String rawPassword) {
        byte[] salt = new byte[SALT_LEN];
        RANDOM.nextBytes(salt);
        byte[] hash = hash(rawPassword, salt);
        return String.format(
            "$argon2id$v=19$m=%d,t=%d,p=%d$%s$%s",
            MEMORY_KIB, ITERATIONS, PARALLELISM,
            Base64.getEncoder().encodeToString(salt),
            Base64.getEncoder().encodeToString(hash)
        );
    }

    public static boolean matches(String rawPassword, String encodedHash) {
        if (encodedHash == null || !encodedHash.startsWith("$argon2id$")) {
            return false;
        }
        String[] parts = encodedHash.split("\\$");
        if (parts.length != 6) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[4]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[5]);
            byte[] actualHash = hash(rawPassword, salt);
            return MessageDigest.isEqual(actualHash, expectedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] hash(String password, byte[] salt) {
        Argon2BytesGenerator generator = new Argon2BytesGenerator();
        generator.init(new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withMemoryAsKB(MEMORY_KIB)
            .withIterations(ITERATIONS)
            .withParallelism(PARALLELISM)
            .withSalt(salt)
            .build());
        byte[] result = new byte[HASH_LEN];
        generator.generateBytes(password.getBytes(java.nio.charset.StandardCharsets.UTF_8), result);
        return result;
    }
}
