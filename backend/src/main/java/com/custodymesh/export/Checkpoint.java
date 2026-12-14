package com.custodymesh.export;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Signed checkpoint of all asset heads at a point in time. */
@Entity
@Table(name = "checkpoints")
public class Checkpoint {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "body_json", nullable = false, columnDefinition = "jsonb")
    private String bodyJson;

    @Column(nullable = false)
    private String signature;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Checkpoint() {
    }

    public Checkpoint(UUID orgId, String bodyJson, String signature) {
        this.orgId = orgId;
        this.bodyJson = bodyJson;
        this.signature = signature;
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public String getBodyJson() { return bodyJson; }
    public String getSignature() { return signature; }
    public Instant getCreatedAt() { return createdAt; }
}
