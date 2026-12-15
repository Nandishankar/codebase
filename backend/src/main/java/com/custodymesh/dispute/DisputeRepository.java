package com.custodymesh.dispute;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisputeRepository extends JpaRepository<Dispute, UUID> {
    List<Dispute> findByOrgIdOrderByCreatedAtDesc(UUID orgId);
    List<Dispute> findByOrgIdAndStatusOrderByCreatedAtDesc(UUID orgId, String status);
    List<Dispute> findByAssetIdOrderByCreatedAtDesc(UUID assetId);
    long countByStatus(String status);
}
