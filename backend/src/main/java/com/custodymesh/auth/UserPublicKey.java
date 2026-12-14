package com.custodymesh.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Ed25519 public key registered for a user device. */
@Entity
@Table(name = "user_public_keys")
public class UserPublicKey {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "device_label", nullable = false)
    private String deviceLabel;

    @Column(name = "public_key", nullable = false, columnDefinition = "TEXT")
    private String publicKey;

    @Column(name = "key_fingerprint", nullable = false)
    private String keyFingerprint;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected UserPublicKey() {
    }

    public UserPublicKey(UUID userId, String deviceLabel, String publicKey, String fingerprint) {
        this.userId = userId;
        this.deviceLabel = deviceLabel;
        this.publicKey = publicKey;
        this.keyFingerprint = fingerprint;
        this.status = "ACTIVE";
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getDeviceLabel() { return deviceLabel; }
    public String getPublicKey() { return publicKey; }
    public String getKeyFingerprint() { return keyFingerprint; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getRevokedAt() { return revokedAt; }

    public void revoke() {
        this.status = "REVOKED";
        this.revokedAt = Instant.now();
    }
}
