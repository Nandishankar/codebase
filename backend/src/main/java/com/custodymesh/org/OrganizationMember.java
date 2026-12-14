package com.custodymesh.org;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Membership between a user and an organization with a role. */
@Entity
@Table(name = "organization_members")
public class OrganizationMember {

    @Id
    private UUID id;

    @Column(name = "org_id", nullable = false)
    private UUID orgId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 32)
    private String role;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected OrganizationMember() {
    }

    public OrganizationMember(UUID orgId, UUID userId, String role) {
        this.orgId = orgId;
        this.userId = userId;
        this.role = role;
        this.status = "ACTIVE";
        this.createdAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public UUID getUserId() { return userId; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void setRole(String role) { this.role = role; }
    public void setStatus(String status) { this.status = status; }
}
