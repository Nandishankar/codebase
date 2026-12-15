package com.custodymesh.asset;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Physical asset tracked in the custody mesh. */
@Entity
@Table(name = "assets")
public class Asset {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(nullable = false)
    private String tag;

    @Column(nullable = false)
    private String name;

    private String serial;

    @Column(nullable = false)
    private String category;

    private String department;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "custodian_id")
    private UUID custodianId;

    @Column(name = "head_seq", nullable = false)
    private long headSeq;

    @Column(name = "head_hash", length = 64)
    private String headHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Asset() {
    }

    public Asset(UUID orgId, String tag, String name, String serial, String category,
                 String department, UUID custodianId) {
        this.orgId = orgId;
        this.tag = tag;
        this.name = name;
        this.serial = serial;
        this.category = category;
        this.department = department;
        this.custodianId = custodianId;
        this.status = "IN_CUSTODY";
        this.headSeq = 0;
        this.headHash = null;
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public String getTag() { return tag; }
    public String getName() { return name; }
    public String getSerial() { return serial; }
    public String getCategory() { return category; }
    public String getDepartment() { return department; }
    public String getStatus() { return status; }
    public UUID getCustodianId() { return custodianId; }
    public long getHeadSeq() { return headSeq; }
    public String getHeadHash() { return headHash; }
    public Instant getCreatedAt() { return createdAt; }

    public void setStatus(String status) { this.status = status; }

    public void setHeadSeq(long headSeq) { this.headSeq = headSeq; }
    public void setHeadHash(String headHash) { this.headHash = headHash; }
}
