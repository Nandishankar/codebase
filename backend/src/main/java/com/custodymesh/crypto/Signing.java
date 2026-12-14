package com.custodymesh.crypto;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;

/**
 * Ed25519 digital signatures using the JDK cryptographic API.
 */
public final class Signing {

    private static final String ALGORITHM = "Ed25519";
    private static final String SIGNATURE_ALGORITHM = "Ed25519";

    private Signing() {
    }

    /**
     * Generate a new Ed25519 key pair.
     *
     * @return generated key pair
     */
    public static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITHM);
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("Ed25519 key generation failed", e);
        }
    }

    /**
     * Sign a message with an Ed25519 private key.
     *
     * @param privateKey signing key
     * @param message    message bytes
     * @return base64-encoded signature
     */
    public static String sign(PrivateKey privateKey, byte[] message) {
        try {
            Signature signer = Signature.getInstance(SIGNATURE_ALGORITHM);
            signer.initSign(privateKey);
            signer.update(message);
            byte[] signature = signer.sign();
            return Base64.getEncoder().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException("Ed25519 signing failed", e);
        }
    }

    /**
     * Verify an Ed25519 signature.
     *
     * @param publicKey  verification key
     * @param message    message bytes
     * @param signature  base64-encoded signature
     * @return true if signature is valid
     */
    public static boolean verify(PublicKey publicKey, byte[] message, String signature) {
        try {
            Signature verifier = Signature.getInstance(SIGNATURE_ALGORITHM);
            verifier.initVerify(publicKey);
            verifier.update(message);
            byte[] signatureBytes = Base64.getDecoder().decode(signature);
            return verifier.verify(signatureBytes);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Decode a base64-encoded public key.
     */
    public static PublicKey decodePublicKey(String base64PublicKey) {
        try {
            java.security.spec.X509EncodedKeySpec spec =
                new java.security.spec.X509EncodedKeySpec(Base64.getDecoder().decode(base64PublicKey));
            java.security.KeyFactory kf = java.security.KeyFactory.getInstance(ALGORITHM);
            return kf.generatePublic(spec);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid public key", e);
        }
    }

    /**
     * Decode a base64-encoded private key.
     */
    public static PrivateKey decodePrivateKey(String base64PrivateKey) {
        try {
            java.security.spec.PKCS8EncodedKeySpec spec =
                new java.security.spec.PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64PrivateKey));
            java.security.KeyFactory kf = java.security.KeyFactory.getInstance(ALGORITHM);
            return kf.generatePrivate(spec);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid private key", e);
        }
    }
}
