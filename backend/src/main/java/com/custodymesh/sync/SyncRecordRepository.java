package com.custodymesh.sync;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SyncRecordRepository extends JpaRepository<SyncRecord, UUID> {
    Optional<SyncRecord> findByUserIdAndOrgIdAndAssetId(UUID userId, UUID orgId, UUID assetId);

    @Query("SELECT s FROM SyncRecord s WHERE s.userId = :userId AND s.orgId = :orgId AND s.assetId IS NULL")
    Optional<SyncRecord> findOrgCursor(@Param("userId") UUID userId, @Param("orgId") UUID orgId);

    @Query("SELECT MAX(s.lastSyncedAt) FROM SyncRecord s WHERE s.userId = :userId AND s.orgId = :orgId")
    Optional<Instant> latestOrgSync(@Param("userId") UUID userId, @Param("orgId") UUID orgId);
}
