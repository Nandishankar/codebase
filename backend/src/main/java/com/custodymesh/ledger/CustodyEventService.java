package com.custodymesh.ledger;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Append-only custody ledger service.
 * Events are never updated or deleted; each event is hash-chained to the previous.
 */
@Service
public class CustodyEventService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final CustodyEventRepository custodyEventRepository;

    public CustodyEventService(CustodyEventRepository custodyEventRepository) {
        this.custodyEventRepository = custodyEventRepository;
    }

    @Transactional
    public CustodyEvent append(UUID orgId, UUID assetId, String type,
                               Object body, UUID relatedTransferId) {
        List<CustodyEvent> prior = custodyEventRepository.findByAssetIdOrderBySeqDesc(assetId);
        long nextSeq = prior.isEmpty() ? 0 : prior.get(0).getSeq() + 1;
        String prevHash = prior.isEmpty()
            ? "0000000000000000000000000000000000000000000000000000000000000000"
            : prior.get(0).getEventHash();

        String bodyJson = toJson(body);
        String eventHash = computeEventHash(type, bodyJson, prevHash, nextSeq);

        CustodyEvent event = new CustodyEvent(orgId, assetId, nextSeq, type,
            prevHash, eventHash, bodyJson);
        return custodyEventRepository.save(event);
    }

    public List<CustodyEvent> findByAsset(UUID assetId) {
        return custodyEventRepository.findByAssetIdOrderBySeqAsc(assetId);
    }

    private String computeEventHash(String type, String bodyJson, String prevHash, long seq) {
        String payload = String.format("%s|%s|%s|%d", type, bodyJson, prevHash, seq);
        return com.custodymesh.crypto.Hashing.sha256Hex(payload);
    }

    private String toJson(Object body) {
        if (body instanceof String s) {
            return s;
        }
        try {
            return MAPPER.writeValueAsString(body);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot serialize event body", e);
        }
    }
}
