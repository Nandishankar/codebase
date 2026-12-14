package com.custodymesh.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class CanonicalJsonTest {

    @Test
    void sortsKeysLexicographically() {
        byte[] result = CanonicalJson.canonicalize("{\"b\":2,\"a\":1}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"a\":1,\"b\":2}");
    }

    @Test
    void differentInputOrderSameCanonicalBytes() {
        byte[] result1 = CanonicalJson.canonicalize("{\"z\":1,\"a\":2,\"m\":3}");
        byte[] result2 = CanonicalJson.canonicalize("{\"a\":2,\"m\":3,\"z\":1}");
        assertThat(result1).isEqualTo(result2);
    }

    @Test
    void nestedObjectRecursivelyCanonicalized() {
        byte[] result = CanonicalJson.canonicalize("{\"outer\":{\"inner\":\"value\",\"z\":1}}");
        assertThat(new String(result, StandardCharsets.UTF_8))
            .isEqualTo("{\"outer\":{\"inner\":\"value\",\"z\":1}}");
    }

    @Test
    void unicodePreservedAsUtf8() {
        byte[] result = CanonicalJson.canonicalize("{\"name\":\"\\u4e2d\\u6587\"}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"name\":\"中文\"}");
    }

    @Test
    void emptyArrayPreserved() {
        byte[] result = CanonicalJson.canonicalize("{\"items\":[]}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"items\":[]}");
    }

    @Test
    void emptyObjectPreserved() {
        byte[] result = CanonicalJson.canonicalize("{\"data\":{}}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"data\":{}}");
    }

    @Test
    void emptyObjectCanonicalizesToBraces() {
        byte[] result = CanonicalJson.canonicalize("{}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{}");
    }

    @Test
    void arrayPreservesElementOrder() {
        byte[] result = CanonicalJson.canonicalize("{\"list\":[1,\"two\",true,null]}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"list\":[1,\"two\",true,null]}");
    }

    @Test
    void stringWithEscapedCharacters() {
        byte[] result = CanonicalJson.canonicalize("{\"msg\":\"hello\\nworld\\t!\"}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"msg\":\"hello\\nworld\\t!\"}");
    }

    @Test
    void largeIntegerPreserved() {
        byte[] result = CanonicalJson.canonicalize("{\"big\":9007199254740991}");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("{\"big\":9007199254740991}");
    }

    @Test
    void floatingPointRejected() {
        assertThatThrownBy(() -> CanonicalJson.canonicalize("{\"value\":1.5}"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Floating-point numbers");
    }

    @Test
    void invalidJsonRejected() {
        assertThatThrownBy(() -> CanonicalJson.canonicalize("{invalid}"))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
