package com.custodymesh.ledger;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Append-only hash-chained custody event. Never updated or deleted. */
@Entity
@Table(name = "custody_events", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"asset_id", "seq"}),
    @UniqueConstraint(columnNames = {"event_hash"})
})
public class CustodyEvent {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Column(nullable = false)
    private long seq;

    @Column(nullable = false, length = 32)
    private String type;

    @Column(name = "prev_hash", nullable = false, length = 64)
    private String prevHash;

    @Column(name = "event_hash", nullable = false, length = 64)
    private String eventHash;

    @Column(name = "body_json", nullable = false, columnDefinition = "jsonb")
    private String bodyJson;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    protected CustodyEvent() {
    }

    public CustodyEvent(UUID orgId, UUID assetId, long seq, String type,
                        String prevHash, String eventHash, String bodyJson) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.seq = seq;
        this.type = type;
        this.prevHash = prevHash;
        this.eventHash = eventHash;
        this.bodyJson = bodyJson;
        this.receivedAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (receivedAt == null) receivedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public UUID getAssetId() { return assetId; }
    public long getSeq() { return seq; }
    public String getType() { return type; }
    public String getPrevHash() { return prevHash; }
    public String getEventHash() { return eventHash; }
    public String getBodyJson() { return bodyJson; }
    public Instant getReceivedAt() { return receivedAt; }
}
