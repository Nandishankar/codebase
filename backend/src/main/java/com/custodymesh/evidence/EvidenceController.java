package com.custodymesh.evidence;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Evidence file metadata endpoints. */
@RestController
@RequestMapping("/api/v1/evidence")
public class EvidenceController {

    private final EvidenceFileRepository evidenceRepository;

    public EvidenceController(EvidenceFileRepository evidenceRepository) {
        this.evidenceRepository = evidenceRepository;
    }

    public record RegisterRequest(UUID orgId, UUID assetId, String sha256,
                                  long size, String mime, String storageKey, UUID uploaderId) {
    }

    public record EvidenceDto(UUID id, UUID orgId, UUID assetId, String sha256,
                              long size, String mime, String storageKey, UUID uploaderId) {
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        var existing = evidenceRepository.findByOrgIdAndSha256(req.orgId, req.sha256);
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Evidence already registered"));
        }
        EvidenceFile ef = new EvidenceFile(req.orgId, req.assetId, req.sha256, req.size,
            req.mime, req.storageKey, req.uploaderId);
        ef = evidenceRepository.save(ef);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(ef));
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<EvidenceDto>> listByAsset(@PathVariable UUID assetId) {
        return ResponseEntity.ok(evidenceRepository.findByAssetId(assetId).stream()
            .map(this::toDto).toList());
    }

    private EvidenceDto toDto(EvidenceFile ef) {
        return new EvidenceDto(ef.getId(), ef.getOrgId(), ef.getAssetId(), ef.getSha256(),
            ef.getSize(), ef.getMime(), ef.getStorageKey(), ef.getUploaderId());
    }
}
