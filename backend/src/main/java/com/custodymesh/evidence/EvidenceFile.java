package com.custodymesh.evidence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Evidence file metadata (photo). Content addressed by SHA-256. */
@Entity
@Table(name = "evidence_files", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"org_id", "sha256"})
})
public class EvidenceFile {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id")
    private UUID assetId;

    @Column(nullable = false, length = 64)
    private String sha256;

    @Column(nullable = false)
    private long size;

    @Column(nullable = false)
    private String mime;

    @Column(name = "storage_key", nullable = false)
    private String storageKey;

    @Column(name = "uploader_id", nullable = false)
    private UUID uploaderId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected EvidenceFile() {
    }

    public EvidenceFile(UUID orgId, UUID assetId, String sha256, long size,
                        String mime, String storageKey, UUID uploaderId) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.sha256 = sha256;
        this.size = size;
        this.mime = mime;
        this.storageKey = storageKey;
        this.uploaderId = uploaderId;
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
    public String getSha256() { return sha256; }
    public long getSize() { return size; }
    public String getMime() { return mime; }
    public String getStorageKey() { return storageKey; }
    public UUID getUploaderId() { return uploaderId; }
    public Instant getCreatedAt() { return createdAt; }
}
