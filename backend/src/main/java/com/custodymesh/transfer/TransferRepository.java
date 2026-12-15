package com.custodymesh.transfer;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {
    List<Transfer> findByAssetIdOrderByCreatedAtDesc(UUID assetId);

    @Query("SELECT t FROM Transfer t WHERE t.toUser = :userId AND t.state = :state")
    List<Transfer> findByToUserAndState(@Param("userId") UUID userId, @Param("state") String state);
}
