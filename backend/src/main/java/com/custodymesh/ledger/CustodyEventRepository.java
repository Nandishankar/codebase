package com.custodymesh.ledger;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustodyEventRepository extends JpaRepository<CustodyEvent, UUID> {
    List<CustodyEvent> findByAssetIdOrderBySeqDesc(UUID assetId);

    List<CustodyEvent> findByAssetIdOrderBySeqAsc(UUID assetId);

    @Query("SELECT e FROM CustodyEvent e WHERE e.assetId = :assetId ORDER BY e.seq DESC")
    List<CustodyEvent> findLatestByAsset(@Param("assetId") UUID assetId);
}
