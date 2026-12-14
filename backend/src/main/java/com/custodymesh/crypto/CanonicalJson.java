package com.custodymesh.crypto;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * RFC 8785 (JCS) canonical JSON serialization with a self-contained JSON parser.
 * Produces deterministic UTF-8 bytes for identical logical values.
 * Rejects floating-point numbers per CustodyMesh design rule.
 * No external JSON library dependency: parses JSON directly into an internal tree.
 */
public final class CanonicalJson {

    private CanonicalJson() {
    }

    /**
     * Canonicalize a JSON string into RFC 8785 canonical UTF-8 bytes.
     *
     * @param json input JSON text
     * @return canonical UTF-8 byte array
     * @throws IllegalArgumentException if input contains floating-point numbers or is invalid
     */
    public static byte[] canonicalize(String json) {
        JsonValue value = parse(json);
        StringBuilder sb = new StringBuilder();
        appendCanonical(value, sb);
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /* ---------- Internal JSON tree ---------- */

    private interface JsonValue {
    }

    private record JsonString(String value) implements JsonValue {
    }

    private record JsonNumber(BigInteger value) implements JsonValue {
    }

    private record JsonBoolean(boolean value) implements JsonValue {
    }

    private record JsonNull() implements JsonValue {
    }

    private record JsonArray(List<JsonValue> elements) implements JsonValue {
    }

    private record JsonObject(Map<String, JsonValue> fields) implements JsonValue {
    }

    /* ---------- Parser ---------- */

    private static JsonValue parse(String json) {
        Parser p = new Parser(json);
        p.skipWhitespace();
        JsonValue value = p.parseValue();
        p.skipWhitespace();
        if (p.pos < p.length) {
            throw new IllegalArgumentException("Trailing characters after JSON value");
        }
        return value;
    }

    private static class Parser {
        private final String json;
        private final int length;
        private int pos;

        Parser(String json) {
            this.json = json;
            this.length = json.length();
            this.pos = 0;
        }

        private char peek() {
            return pos < length ? json.charAt(pos) : '\0';
        }

        private char consume() {
            return pos < length ? json.charAt(pos++) : '\0';
        }

        private boolean consume(char expected) {
            if (peek() == expected) {
                pos++;
                return true;
            }
            return false;
        }

        private void skipWhitespace() {
            while (pos < length) {
                char c = json.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        private JsonValue parseValue() {
            skipWhitespace();
            char c = peek();
            switch (c) {
                case '{' -> { return parseObject(); }
                case '[' -> { return parseArray(); }
                case '"' -> { return new JsonString(parseString()); }
                case 't', 'f' -> { return new JsonBoolean(parseBoolean()); }
                case 'n' -> { return parseNull(); }
                default -> { return new JsonNumber(parseNumber()); }
            }
        }

        private JsonObject parseObject() {
            consume('{');
            skipWhitespace();
            Map<String, JsonValue> fields = new LinkedHashMap<>();
            if (peek() == '}') {
                consume('}');
                return new JsonObject(fields);
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                if (!consume(':')) {
                    throw new IllegalArgumentException("Expected ':' after object key");
                }
                skipWhitespace();
                JsonValue value = parseValue();
                fields.put(key, value);
                skipWhitespace();
                if (consume(',')) {
                    continue;
                }
                if (consume('}')) {
                    break;
                }
                throw new IllegalArgumentException("Expected ',' or '}' in object");
            }
            return new JsonObject(fields);
        }

        private JsonArray parseArray() {
            consume('[');
            skipWhitespace();
            List<JsonValue> elements = new ArrayList<>();
            if (peek() == ']') {
                consume(']');
                return new JsonArray(elements);
            }
            while (true) {
                JsonValue value = parseValue();
                elements.add(value);
                skipWhitespace();
                if (consume(',')) {
                    continue;
                }
                if (consume(']')) {
                    break;
                }
                throw new IllegalArgumentException("Expected ',' or ']' in array");
            }
            return new JsonArray(elements);
        }

        private String parseString() {
            consume('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                if (pos >= length) {
                    throw new IllegalArgumentException("Unterminated string");
                }
                char c = consume();
                if (c == '"') {
                    break;
                }
                if (c == '\\') {
                    char esc = consume();
                    switch (esc) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            String hex = json.substring(pos, pos + 4);
                            pos += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw new IllegalArgumentException("Invalid escape: \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private boolean parseBoolean() {
            if (json.startsWith("true", pos)) {
                pos += 4;
                return true;
            }
            if (json.startsWith("false", pos)) {
                pos += 5;
                return false;
            }
            throw new IllegalArgumentException("Invalid boolean literal");
        }

        private JsonValue parseNull() {
            if (!json.startsWith("null", pos)) {
                throw new IllegalArgumentException("Invalid null literal");
            }
            pos += 4;
            return new JsonNull();
        }

        private BigInteger parseNumber() {
            int start = pos;
            if (peek() == '-') {
                pos++;
            }
            while (pos < length && Character.isDigit(json.charAt(pos))) {
                pos++;
            }
            boolean hasFraction = false;
            if (peek() == '.') {
                hasFraction = true;
                pos++;
                while (pos < length && Character.isDigit(json.charAt(pos))) {
                    pos++;
                }
            }
            boolean hasExponent = false;
            if (peek() == 'e' || peek() == 'E') {
                hasExponent = true;
                pos++;
                if (peek() == '+' || peek() == '-') {
                    pos++;
                }
                while (pos < length && Character.isDigit(json.charAt(pos))) {
                    pos++;
                }
            }
            String numStr = json.substring(start, pos);

            if (hasFraction || hasExponent) {
                BigDecimal decimal = new BigDecimal(numStr);
                BigInteger bigInt = decimal.toBigInteger();
                if (decimal.compareTo(new BigDecimal(bigInt)) != 0) {
                    throw new IllegalArgumentException("Floating-point numbers are not allowed in signed payloads");
                }
                return bigInt;
            }
            return new BigInteger(numStr);
        }
    }

    /* ---------- Canonicalization ---------- */

    private static void appendCanonical(JsonValue value, StringBuilder sb) {
        if (value instanceof JsonObject obj) {
            sb.append('{');
            TreeSet<String> sortedKeys = new TreeSet<>(obj.fields().keySet());
            boolean first = true;
            for (String key : sortedKeys) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                appendString(key, sb);
                sb.append(':');
                appendCanonical(obj.fields().get(key), sb);
            }
            sb.append('}');
        } else if (value instanceof JsonArray arr) {
            sb.append('[');
            boolean first = true;
            for (JsonValue element : arr.elements()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                appendCanonical(element, sb);
            }
            sb.append(']');
        } else if (value instanceof JsonString str) {
            appendString(str.value(), sb);
        } else if (value instanceof JsonNumber num) {
            sb.append(num.value().toString());
        } else if (value instanceof JsonBoolean bool) {
            sb.append(bool.value() ? "true" : "false");
        } else if (value instanceof JsonNull) {
            sb.append("null");
        } else {
            throw new IllegalArgumentException("Unknown JSON value type");
        }
    }

    private static void appendString(String value, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
