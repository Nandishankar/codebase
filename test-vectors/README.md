# CustodyMesh Shared Crypto Test Vectors

This directory holds shared JSON test vectors used by both the Java backend and TypeScript frontend/verifier during Phase 1.

Each test vector validates:
1. Input JSON object
2. Canonical JSON according to RFC 8785 (JCS)
3. Canonical UTF-8 bytes (hex-encoded)
4. SHA-256 hash (lowercase hex)
5. Ed25519 signature and verification

Test vectors are language-agnostic: Java and TypeScript must produce identical results.
