package com.custodymesh.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import org.junit.jupiter.api.Test;

/**
 * Security attack tests per Part 6 of Phase 1 specification.
 */
class SecurityTest {

    @Test
    void oneCharacterChangeFailsVerification() {
        KeyPair pair = Signing.generateKeyPair();
        String signature = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER,
            "{\"assetId\":\"abc123\",\"value\":100}");
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER,
            "{\"assetId\":\"abc123\",\"value\":101}", signature)).isFalse();
    }

    @Test
    void eventBodyChangeChangesHash() {
        String h1 = ContextSigning.eventHash("{\"type\":\"HANDOFF\",\"assetId\":\"abc\"}");
        String h2 = ContextSigning.eventHash("{\"type\":\"HANDOFF\",\"assetId\":\"abd\"}");
        assertThat(h1).isNotEqualTo(h2);
    }

    @Test
    void contextPrefixChangeFailsVerification() {
        KeyPair pair = Signing.generateKeyPair();
        String signature = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}");
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_ACCEPTANCE,
            "{\"a\":1}", signature)).isFalse();
    }

    @Test
    void incorrectPublicKeyFailsVerification() {
        KeyPair p1 = Signing.generateKeyPair();
        KeyPair p2 = Signing.generateKeyPair();
        String sig = ContextSigning.sign(p1.getPrivate(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}");
        assertThat(ContextSigning.verify(p2.getPublic(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}", sig)).isFalse();
    }

    @Test
    void malformedSignatureRejectedSafely() {
        KeyPair pair = Signing.generateKeyPair();
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER,
            "{\"a\":1}", "!!!invalid!!!")).isFalse();
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER,
            "{\"a\":1}", "")).isFalse();
    }

    @Test
    void reorderingJsonPropertiesProducesIdenticalBytes() {
        byte[] r1 = CanonicalJson.canonicalize("{\"c\":3,\"a\":1,\"b\":2}");
        byte[] r2 = CanonicalJson.canonicalize("{\"a\":1,\"b\":2,\"c\":3}");
        assertThat(r1).isEqualTo(r2);
    }

    @Test
    void modifyingNestedObjectChangesHash() {
        byte[] b1 = CanonicalJson.canonicalize("{\"outer\":{\"inner\":\"original\"}}");
        byte[] b2 = CanonicalJson.canonicalize("{\"outer\":{\"inner\":\"modified\"}}");
        assertThat(b1).isNotEqualTo(b2);
        assertThat(Hashing.sha256Hex(new String(b1, StandardCharsets.UTF_8)))
            .isNotEqualTo(Hashing.sha256Hex(new String(b2, StandardCharsets.UTF_8)));
    }

    @Test
    void invalidNumericInputRejected() {
        assertThatThrownBy(() -> CanonicalJson.canonicalize("{\"value\":1.5}"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CanonicalJson.canonicalize("{\"value\":0.001}"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void wrongSignatureEncodingRejected() {
        KeyPair pair = Signing.generateKeyPair();
        String sig = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}");
        String truncated = sig.substring(0, 10);
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}", truncated)).isFalse();
    }

    @Test
    void tamperedEventBodyProducesDifferentHash() {
        String h1 = ContextSigning.eventHash("{\"type\":\"HANDOFF\",\"seq\":0,\"prevHash\":\"0000\"}");
        String h2 = ContextSigning.eventHash("{\"type\":\"HANDOFF\",\"seq\":1,\"prevHash\":\"0000\"}");
        assertThat(h1).isNotEqualTo(h2);
    }

    @Test
    void signatureFromOneContextFailsUnderAnother() {
        KeyPair pair = Signing.generateKeyPair();
        String sig = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_EVENT, "{\"a\":1}");
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER, "{\"a\":1}", sig)).isFalse();
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_ACCEPTANCE, "{\"a\":1}", sig)).isFalse();
    }
}
