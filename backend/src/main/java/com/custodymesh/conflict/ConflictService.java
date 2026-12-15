package com.custodymesh.conflict;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Conflict service: records detected custody conflicts (e.g. divergent asset
 * heads after offline sync) and manages their resolution.
 */
@Service
public class ConflictService {

    private final ConflictRepository conflictRepository;

    public ConflictService(ConflictRepository conflictRepository) {
        this.conflictRepository = conflictRepository;
    }

    public Conflict record(UUID orgId, UUID assetId, String type,
                           long serverHeadSeq, String serverHeadHash,
                           Long clientHeadSeq, String clientHeadHash) {
        Conflict c = new Conflict(orgId, assetId, type,
            serverHeadSeq, serverHeadHash, clientHeadSeq, clientHeadHash);
        return conflictRepository.save(c);
    }

    @Transactional(readOnly = true)
    public List<Conflict> listByOrg(UUID orgId) {
        return conflictRepository.findByOrgIdOrderByCreatedAtDesc(orgId);
    }

    @Transactional(readOnly = true)
    public List<Conflict> listOpenByOrg(UUID orgId) {
        return conflictRepository.findByOrgIdAndStatusOrderByCreatedAtDesc(orgId, "OPEN");
    }

    @Transactional(readOnly = true)
    public Conflict get(UUID id) {
        return conflictRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Conflict not found: " + id));
    }

    @Transactional
    public Conflict resolve(UUID id, String resolution, UUID resolvedBy) {
        Conflict c = get(id);
        c.setResolution(resolution);
        c.setResolvedBy(resolvedBy);
        c.setResolvedAt(Instant.now());
        c.setStatus("RESOLVED");
        return conflictRepository.save(c);
    }
}
