package com.custodymesh.sync;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Tracks the last sync cursor per user/org (+ optional asset), enabling
 * incremental pull and idempotent push for offline clients.
 */
@Entity
@Table(name = "sync_records", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "org_id", "asset_id"})
})
public class SyncRecord {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id")
    private UUID assetId;

    @Column(name = "last_synced_at", nullable = false)
    private Instant lastSyncedAt;

    @Version
    private long version;

    protected SyncRecord() {
    }

    public SyncRecord(UUID userId, UUID orgId, UUID assetId, Instant lastSyncedAt) {
        this.userId = userId;
        this.orgId = orgId;
        this.assetId = assetId;
        this.lastSyncedAt = lastSyncedAt;
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (lastSyncedAt == null) lastSyncedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getOrgId() { return orgId; }
    public UUID getAssetId() { return assetId; }
    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public long getVersion() { return version; }

    public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
}
