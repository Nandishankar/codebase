package com.custodymesh.crypto;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;

/**
 * Context-prefixed signing per CustodyMesh design document section 4.
 *
 * Signed bytes format: context prefix + newline + canonical JSON
 *
 * Contexts:
 *   CustodyMesh:v1:offer    - signed by sender
 *   CustodyMesh:v1:acceptance - signed by receiver
 *   CustodyMesh:v1:event     - event hashing (SHA-256 of prefixed canonical body)
 */
public final class ContextSigning {

    public static final String CONTEXT_OFFER = "CustodyMesh:v1:offer";
    public static final String CONTEXT_ACCEPTANCE = "CustodyMesh:v1:acceptance";
    public static final String CONTEXT_EVENT = "CustodyMesh:v1:event";

    private ContextSigning() {
    }

    /**
     * Build signing bytes: context prefix + newline + canonical JSON bytes.
     */
    public static byte[] signingBytes(String context, String canonicalJson) {
        return (context + "\n" + canonicalJson).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Sign an offer: context prefix CustodyMesh:v1:offer + canonical JSON.
     */
    public static byte[] offerSigningBytes(String canonicalOfferJson) {
        return signingBytes(CONTEXT_OFFER, canonicalOfferJson);
    }

    /**
     * Sign an acceptance: context prefix CustodyMesh:v1:acceptance + canonical JSON.
     */
    public static byte[] acceptanceSigningBytes(String canonicalAcceptanceJson) {
        return signingBytes(CONTEXT_ACCEPTANCE, canonicalAcceptanceJson);
    }

    /**
     * Build event hashing bytes: CustodyMesh:v1:event + canonical event body.
     * Server receive time is NOT part of the hash.
     */
    public static byte[] eventHashingBytes(String canonicalEventBodyJson) {
        return signingBytes(CONTEXT_EVENT, canonicalEventBodyJson);
    }

    /**
     * Compute the SHA-256 event hash per design document section 4.
     */
    public static String eventHash(String canonicalEventBodyJson) {
        return Hashing.sha256Hex(eventHashingBytes(canonicalEventBodyJson));
    }

    /**
     * Sign with context prefix.
     */
    public static String sign(PrivateKey privateKey, String context, String canonicalJson) {
        return Signing.sign(privateKey, signingBytes(context, canonicalJson));
    }

    /**
     * Verify with context prefix.
     */
    public static boolean verify(PublicKey publicKey, String context, String canonicalJson, String signature) {
        return Signing.verify(publicKey, signingBytes(context, canonicalJson), signature);
    }
}
