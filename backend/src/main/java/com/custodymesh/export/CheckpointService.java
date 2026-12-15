package com.custodymesh.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.custodymesh.asset.Asset;
import com.custodymesh.asset.AssetRepository;
import com.custodymesh.ledger.CustodyEventService;

/**
 * Checkpoint service: creates a signed snapshot of all asset head states
 * at a point in time, enabling independent offline verification.
 */
@Service
public class CheckpointService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final CheckpointRepository checkpointRepository;
    private final AssetRepository assetRepository;
    private final CustodyEventService custodyEventService;

    public CheckpointService(CheckpointRepository checkpointRepository,
                             AssetRepository assetRepository,
                             CustodyEventService custodyEventService) {
        this.checkpointRepository = checkpointRepository;
        this.assetRepository = assetRepository;
        this.custodyEventService = custodyEventService;
    }

    @Transactional
    public Checkpoint create(UUID orgId, String signedBy, String signature) {
        List<Asset> assets = assetRepository.findByOrgId(orgId);
        String bodyJson;
        try {
            bodyJson = MAPPER.writeValueAsString(Map.of(
                "orgId", orgId,
                "createdAt", Instant.now().toString(),
                "assetCount", assets.size(),
                "heads", assets
            ));
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot build checkpoint body", e);
        }

        Checkpoint checkpoint = new Checkpoint(orgId, bodyJson, signature);
        return checkpointRepository.save(checkpoint);
    }

    public List<Checkpoint> listByOrg(UUID orgId) {
        return checkpointRepository.findByOrgIdOrderByCreatedAtDesc(orgId);
    }
}
