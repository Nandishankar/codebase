package com.custodymesh.crypto;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.KeyPair;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ContextSigningTest {

    @Test
    void offerSigningBytesIncludeContextPrefix() {
        KeyPair pair = Signing.generateKeyPair();
        String canonical = "{\"assetId\":\"abc\",\"fromUser\":\"user1\"}";
        byte[] bytes = ContextSigning.offerSigningBytes(canonical);
        String text = new String(bytes, StandardCharsets.UTF_8);
        assertThat(text).startsWith(ContextSigning.CONTEXT_OFFER + "\n");
        assertThat(text).endsWith(canonical);
    }

    @Test
    void acceptanceSigningBytesIncludeContextPrefix() {
        byte[] bytes = ContextSigning.acceptanceSigningBytes("{\"offerHash\":\"abc\"}");
        String text = new String(bytes, StandardCharsets.UTF_8);
        assertThat(text).startsWith(ContextSigning.CONTEXT_ACCEPTANCE + "\n");
    }

    @Test
    void eventHashingBytesIncludeContextPrefix() {
        byte[] bytes = ContextSigning.eventHashingBytes("{\"type\":\"HANDOFF\"}");
        String text = new String(bytes, StandardCharsets.UTF_8);
        assertThat(text).startsWith(ContextSigning.CONTEXT_EVENT + "\n");
    }

    @Test
    void signAndVerifyWithContext() {
        KeyPair pair = Signing.generateKeyPair();
        String canonical = "{\"assetId\":\"abc\"}";
        String signature = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, canonical);
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER, canonical, signature))
            .isTrue();
    }

    @Test
    void wrongContextFailsVerification() {
        KeyPair pair = Signing.generateKeyPair();
        String canonical = "{\"assetId\":\"abc\"}";
        String signature = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, canonical);
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_ACCEPTANCE, canonical, signature))
            .isFalse();
    }

    @Test
    void tamperedCanonicalJsonFailsVerification() {
        KeyPair pair = Signing.generateKeyPair();
        String signature = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}");
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER, "{\"a\":2}", signature))
            .isFalse();
    }

    @Test
    void eventHashIsDeterministic() {
        String body = "{\"type\":\"HANDOFF\",\"assetId\":\"abc\"}";
        String hash1 = ContextSigning.eventHash(body);
        String hash2 = ContextSigning.eventHash(body);
        assertThat(hash1).isEqualTo(hash2);
        assertThat(hash1).matches("[0-9a-f]{64}");
    }

    @Test
    void differentBodiesProduceDifferentEventHashes() {
        String hash1 = ContextSigning.eventHash("{\"type\":\"HANDOFF\"}");
        String hash2 = ContextSigning.eventHash("{\"type\":\"REGISTRATION\"}");
        assertThat(hash1).isNotEqualTo(hash2);
    }
}
