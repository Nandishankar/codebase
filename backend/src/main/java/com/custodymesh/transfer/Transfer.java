package com.custodymesh.transfer;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Transfer offer between two users for one asset. */
@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId;

    @Column(name = "from_user", nullable = false)
    private UUID fromUser;

    @Column(name = "to_user", nullable = false)
    private UUID toUser;

    @Column(nullable = false, length = 32)
    private String state;

    @Column(name = "offer_json", nullable = false, columnDefinition = "jsonb")
    private String offerJson;

    @Column(name = "sender_sig", nullable = false)
    private String senderSig;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Transfer() {
    }

    public Transfer(UUID orgId, UUID assetId, UUID fromUser, UUID toUser,
                    String offerJson, String senderSig, Instant expiresAt) {
        this.orgId = orgId;
        this.assetId = assetId;
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.state = "PENDING_ACCEPTANCE";
        this.offerJson = offerJson;
        this.senderSig = senderSig;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
        if (updatedAt == null) updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public UUID getAssetId() { return assetId; }
    public UUID getFromUser() { return fromUser; }
    public UUID getToUser() { return toUser; }
    public String getState() { return state; }
    public String getOfferJson() { return offerJson; }
    public String getSenderSig() { return senderSig; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setState(String state) { this.state = state; this.updatedAt = Instant.now(); }
}
