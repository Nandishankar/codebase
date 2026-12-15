package com.custodymesh.dispute;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** A user-filed dispute over a custody conflict or transfer. */
@Entity
@Table(name = "disputes")
public class Dispute {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Column(name = "filed_by", nullable = false)
    private UUID filedBy;

    @Column(length = 255, nullable = false)
    private String reason;

    @Column(name = "resolution", length = 1024)
    private String resolution;

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false, length = 20)
    private String status;

    protected Dispute() {
    }

    public Dispute(UUID orgId, UUID assetId, UUID filedBy, String reason) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.filedBy = filedBy;
        this.reason = reason;
        this.status = "OPEN";
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
        if (status == null) status = "OPEN";
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public UUID getAssetId() { return assetId; }
    public UUID getFiledBy() { return filedBy; }
    public String getReason() { return reason; }
    public String getResolution() { return resolution; }
    public UUID getResolvedBy() { return resolvedBy; }
    public Instant getResolvedAt() { return resolvedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }

    public void setResolution(String resolution) { this.resolution = resolution; }
    public void setResolvedBy(UUID resolvedBy) { this.resolvedBy = resolvedBy; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    public void setStatus(String status) { this.status = status; }
}
