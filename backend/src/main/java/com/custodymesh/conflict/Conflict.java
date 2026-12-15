package com.custodymesh.conflict;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** A detected custody conflict (e.g. divergent asset head after offline sync). */
@Entity
@Table(name = "conflicts")
public class Conflict {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Column(nullable = false, length = 32)
    private String type;

    @Column(name = "server_head_seq", nullable = false)
    private long serverHeadSeq;

    @Column(name = "server_head_hash", length = 64, nullable = false)
    private String serverHeadHash;

    @Column(name = "client_head_seq")
    private Long clientHeadSeq;

    @Column(name = "client_head_hash", length = 64)
    private String clientHeadHash;

    @Column(name = "resolution", length = 64)
    private String resolution;

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    protected Conflict() {
    }

    public Conflict(UUID orgId, UUID assetId, String type,
                    long serverHeadSeq, String serverHeadHash,
                    Long clientHeadSeq, String clientHeadHash) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.type = type;
        this.serverHeadSeq = serverHeadSeq;
        this.serverHeadHash = serverHeadHash;
        this.clientHeadSeq = clientHeadSeq;
        this.clientHeadHash = clientHeadHash;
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
    public String getType() { return type; }
    public long getServerHeadSeq() { return serverHeadSeq; }
    public String getServerHeadHash() { return serverHeadHash; }
    public Long getClientHeadSeq() { return clientHeadSeq; }
    public String getClientHeadHash() { return clientHeadHash; }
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
