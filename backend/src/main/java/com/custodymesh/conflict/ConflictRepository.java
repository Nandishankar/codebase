package com.custodymesh.conflict;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConflictRepository extends JpaRepository<Conflict, UUID> {
    List<Conflict> findByOrgIdOrderByCreatedAtDesc(UUID orgId);
    List<Conflict> findByOrgIdAndStatusOrderByCreatedAtDesc(UUID orgId, String status);
    List<Conflict> findByAssetIdOrderByCreatedAtDesc(UUID assetId);
    long countByStatus(String status);
}
