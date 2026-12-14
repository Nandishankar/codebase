package com.custodymesh.dispute;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Dispute raised against a transfer or asset. */
@Entity
@Table(name = "disputes")
public class Dispute {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Column(name = "transfer_id")
    private UUID transferId;

    @Column(name = "raised_by", nullable = false)
    private UUID raisedBy;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    protected Dispute() {
    }

    public Dispute(UUID orgId, UUID assetId, UUID transferId, UUID raisedBy, String title, String description) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.transferId = transferId;
        this.raisedBy = raisedBy;
        this.status = "OPEN";
        this.title = title;
        this.description = description;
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
    public UUID getRaisedBy() { return raisedBy; }
    public String getStatus() { return status; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getClosedAt() { return closedAt; }

    public void close() {
        this.status = "CLOSED";
        this.closedAt = Instant.now();
    }
}
