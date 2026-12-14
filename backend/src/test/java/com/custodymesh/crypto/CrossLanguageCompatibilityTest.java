package com.custodymesh.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class CrossLanguageCompatibilityTest {

    @Test
    void canonicalizationSortsKeys() {
        assertThat(new String(CanonicalJson.canonicalize("{\"b\":2,\"a\":1}"), StandardCharsets.UTF_8))
            .isEqualTo("{\"a\":1,\"b\":2}");
    }

    @Test
    void canonicalizationSameBytesForDifferentKeyOrder() {
        byte[] r1 = CanonicalJson.canonicalize("{\"z\":1,\"a\":2,\"m\":3}");
        byte[] r2 = CanonicalJson.canonicalize("{\"a\":2,\"m\":3,\"z\":1}");
        assertThat(r1).isEqualTo(r2);
    }

    @Test
    void canonicalizationNestedKeysSorted() {
        assertThat(new String(CanonicalJson.canonicalize("{\"outer\":{\"z\":1,\"inner\":\"value\"}}"), StandardCharsets.UTF_8))
            .isEqualTo("{\"outer\":{\"inner\":\"value\",\"z\":1}}");
    }

    @Test
    void canonicalizationUnicodePreserved() {
        assertThat(new String(CanonicalJson.canonicalize("{\"name\":\"\\u4e2d\\u6587\"}"), StandardCharsets.UTF_8))
            .isEqualTo("{\"name\":\"中文\"}");
    }

    @Test
    void canonicalizationEmptyArrayAndObject() {
        assertThat(new String(CanonicalJson.canonicalize("{\"items\":[],\"data\":{}}"), StandardCharsets.UTF_8))
            .isEqualTo("{\"data\":{},\"items\":[]}");
    }

    @Test
    void sha256EmptyStringMatchesKnownVector() {
        assertThat(Hashing.sha256Hex(""))
            .isEqualTo("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
    }

    @Test
    void sha256HelloMatchesKnownVector() {
        assertThat(Hashing.sha256Hex("hello"))
            .isEqualTo("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824");
    }

    @Test
    void sha256IsDeterministic() {
        assertThat(Hashing.sha256Hex("test")).isEqualTo(Hashing.sha256Hex("test"));
    }

    @Test
    void floatingPointRejected() {
        assertThatThrownBy(() -> CanonicalJson.canonicalize("{\"value\":1.5}"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void invalidJsonRejected() {
        assertThatThrownBy(() -> CanonicalJson.canonicalize("{invalid}"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void contextPrefixesMatchDesignDocument() {
        assertThat(ContextSigning.CONTEXT_OFFER).isEqualTo("CustodyMesh:v1:offer");
        assertThat(ContextSigning.CONTEXT_ACCEPTANCE).isEqualTo("CustodyMesh:v1:acceptance");
        assertThat(ContextSigning.CONTEXT_EVENT).isEqualTo("CustodyMesh:v1:event");
    }

    @Test
    void eventHashDeterministicAnd64Chars() {
        String body = "{\"type\":\"HANDOFF\",\"assetId\":\"abc\"}";
        String h1 = ContextSigning.eventHash(body);
        String h2 = ContextSigning.eventHash(body);
        assertThat(h1).isEqualTo(h2);
        assertThat(h1).matches("[0-9a-f]{64}");
    }

    @Test
    void differentBodiesDifferentEventHash() {
        assertThat(ContextSigning.eventHash("{\"type\":\"HANDOFF\"}"))
            .isNotEqualTo(ContextSigning.eventHash("{\"type\":\"REGISTRATION\"}"));
    }

    @Test
    void wrongContextFailsVerification() throws Exception {
        var pair = Signing.generateKeyPair();
        String canonical = "{\"assetId\":\"abc\"}";
        String sig = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, canonical);
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_ACCEPTANCE, canonical, sig))
            .isFalse();
    }

    @Test
    void signAndVerifyRoundTrip() throws Exception {
        var pair = Signing.generateKeyPair();
        String canonical = "{\"assetId\":\"abc\"}";
        String sig = ContextSigning.sign(pair.getPrivate(), ContextSigning.CONTEXT_OFFER, canonical);
        assertThat(ContextSigning.verify(pair.getPublic(), ContextSigning.CONTEXT_OFFER, canonical, sig))
            .isTrue();
    }
}
