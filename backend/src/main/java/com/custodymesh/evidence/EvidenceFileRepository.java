package com.custodymesh.evidence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvidenceFileRepository extends JpaRepository<EvidenceFile, UUID> {
    Optional<EvidenceFile> findByOrgIdAndSha256(UUID orgId, String sha256);

    List<EvidenceFile> findByAssetId(UUID assetId);
}
