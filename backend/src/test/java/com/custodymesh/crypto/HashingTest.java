package com.custodymesh.crypto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HashingTest {

    @Test
    void sha256OfEmptyString() {
        String hash = Hashing.sha256Hex("");
        assertThat(hash).isEqualTo(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
    }

    @Test
    void sha256OfHello() {
        String hash = Hashing.sha256Hex("hello");
        assertThat(hash).isEqualTo(
            "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824");
    }

    @Test
    void sha256IsLowercaseHex() {
        String hash = Hashing.sha256Hex("test");
        assertThat(hash).matches("[0-9a-f]{64}");
    }

    @Test
    void sha256ByteInputMatchesStringInput() {
        String fromString = Hashing.sha256Hex("hello");
        String fromBytes = Hashing.sha256Hex("hello".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertThat(fromBytes).isEqualTo(fromString);
    }

    @Test
    void differentInputsProduceDifferentHashes() {
        String hash1 = Hashing.sha256Hex("hello");
        String hash2 = Hashing.sha256Hex("hellp");
        assertThat(hash1).isNotEqualTo(hash2);
    }
}
