package com.custodymesh.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.KeyPair;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class SigningTest {

    @Test
    void generateKeyPairProducesNonNullKeys() {
        KeyPair pair = Signing.generateKeyPair();
        assertThat(pair.getPublic()).isNotNull();
        assertThat(pair.getPrivate()).isNotNull();
    }

    @Test
    void signAndVerifyRoundTrip() {
        KeyPair pair = Signing.generateKeyPair();
        byte[] message = "test message".getBytes(StandardCharsets.UTF_8);
        String signature = Signing.sign(pair.getPrivate(), message);
        assertThat(Signing.verify(pair.getPublic(), message, signature)).isTrue();
    }

    @Test
    void modifiedMessageFailsVerification() {
        KeyPair pair = Signing.generateKeyPair();
        byte[] message = "original".getBytes(StandardCharsets.UTF_8);
        String signature = Signing.sign(pair.getPrivate(), message);
        byte[] tampered = "tampered".getBytes(StandardCharsets.UTF_8);
        assertThat(Signing.verify(pair.getPublic(), tampered, signature)).isFalse();
    }

    @Test
    void wrongKeyFailsVerification() {
        KeyPair pair1 = Signing.generateKeyPair();
        KeyPair pair2 = Signing.generateKeyPair();
        byte[] message = "test".getBytes(StandardCharsets.UTF_8);
        String signature = Signing.sign(pair1.getPrivate(), message);
        assertThat(Signing.verify(pair2.getPublic(), message, signature)).isFalse();
    }

    @Test
    void invalidSignatureRejectedSafely() {
        KeyPair pair = Signing.generateKeyPair();
        byte[] message = "test".getBytes(StandardCharsets.UTF_8);
        assertThat(Signing.verify(pair.getPublic(), message, "not-a-valid-signature")).isFalse();
    }

    @Test
    void differentKeyPairsProduceDifferentSignatures() {
        KeyPair pair1 = Signing.generateKeyPair();
        KeyPair pair2 = Signing.generateKeyPair();
        byte[] message = "same message".getBytes(StandardCharsets.UTF_8);
        String sig1 = Signing.sign(pair1.getPrivate(), message);
        String sig2 = Signing.sign(pair2.getPrivate(), message);
        assertThat(sig1).isNotEqualTo(sig2);
    }
}
