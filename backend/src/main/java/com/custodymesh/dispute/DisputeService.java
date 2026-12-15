package com.custodymesh.dispute;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dispute service: users file disputes over custody conflicts or transfers;
 * administrators resolve them.
 */
@Service
public class DisputeService {

    private final DisputeRepository disputeRepository;

    public DisputeService(DisputeRepository disputeRepository) {
        this.disputeRepository = disputeRepository;
    }

    public Dispute file(UUID orgId, UUID assetId, UUID filedBy, String reason) {
        Dispute d = new Dispute(orgId, assetId, filedBy, reason);
        return disputeRepository.save(d);
    }

    @Transactional(readOnly = true)
    public List<Dispute> listByOrg(UUID orgId) {
        return disputeRepository.findByOrgIdOrderByCreatedAtDesc(orgId);
    }

    @Transactional(readOnly = true)
    public List<Dispute> listOpenByOrg(UUID orgId) {
        return disputeRepository.findByOrgIdAndStatusOrderByCreatedAtDesc(orgId, "OPEN");
    }

    @Transactional(readOnly = true)
    public Dispute get(UUID id) {
        return disputeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Dispute not found: " + id));
    }

    @Transactional
    public Dispute resolve(UUID id, String resolution, UUID resolvedBy) {
        Dispute d = get(id);
        d.setResolution(resolution);
        d.setResolvedBy(resolvedBy);
        d.setResolvedAt(Instant.now());
        d.setStatus("RESOLVED");
        return disputeRepository.save(d);
    }

    @Transactional
    public Dispute reject(UUID id, String resolution, UUID resolvedBy) {
        Dispute d = get(id);
        d.setResolution(resolution);
        d.setResolvedBy(resolvedBy);
        d.setResolvedAt(Instant.now());
        d.setStatus("REJECTED");
        return disputeRepository.save(d);
    }
}
