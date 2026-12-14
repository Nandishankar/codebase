package com.custodymesh.sync;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Preserved conflicting handoff that could not be appended to the chain. */
@Entity
@Table(name = "sync_conflicts")
public class SyncConflict {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Column(name = "transfer_id")
    private UUID transferId;

    @Column(name = "body_json", nullable = false, columnDefinition = "jsonb")
    private String bodyJson;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "resolution_event_id")
    private UUID resolutionEventId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    protected SyncConflict() {
    }

    public SyncConflict(UUID orgId, UUID assetId, UUID transferId, String bodyJson, String reason) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.transferId = transferId;
        this.bodyJson = bodyJson;
        this.reason = reason;
        this.status = "OPEN";
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public UUID getAssetId() { return assetId; }
    public UUID getTransferId() { return transferId; }
    public String getBodyJson() { return bodyJson; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public UUID getResolutionEventId() { return resolutionEventId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }

    public void resolve(UUID resolutionEventId) {
        this.status = "RESOLVED";
        this.resolutionEventId = resolutionEventId;
        this.resolvedAt = Instant.now();
    }
}
