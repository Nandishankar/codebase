package com.custodymesh.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.custodymesh.asset.AssetRepository;
import com.custodymesh.evidence.EvidenceFileRepository;
import com.custodymesh.ledger.CustodyEventService;
import com.custodymesh.transfer.TransferRepository;
/**
 * Export controller: produces a verification package (manifest) containing
 * all custody data for an asset or organization, suitable for packaging into
 * a ZIP and verifying offline with the standalone verifier.
 */
@RestController
@RequestMapping("/api/v1/export")
public class ExportController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final AssetRepository assetRepository;
    private final EvidenceFileRepository evidenceRepository;
    private final CustodyEventService custodyEventService;
    private final TransferRepository transferRepository;

    public ExportController(AssetRepository assetRepository,
                            EvidenceFileRepository evidenceRepository,
                            CustodyEventService custodyEventService,
                            TransferRepository transferRepository) {
        this.assetRepository = assetRepository;
        this.evidenceRepository = evidenceRepository;
        this.custodyEventService = custodyEventService;
        this.transferRepository = transferRepository;
    }

    public record ExportRequest(UUID orgId, UUID assetId) {
    }

    @PostMapping("/package")
    @Transactional(readOnly = true)
    public ResponseEntity<?> createPackage(@RequestBody ExportRequest req) {
        try {
            Map<String, Object> manifest = new LinkedHashMap<>();
            manifest.put("exportedAt", Instant.now().toString());
            manifest.put("orgId", req.orgId);
            manifest.put("assetId", req.assetId);

            if (req.assetId != null) {
                var asset = assetRepository.findById(req.assetId);
                manifest.put("asset", asset.map(a -> Map.of(
                    "id", a.getId(), "tag", a.getTag(), "name", a.getName(),
                    "status", a.getStatus(), "headSeq", a.getHeadSeq(), "headHash", a.getHeadHash()
                )).orElse(null));
                manifest.put("events", custodyEventService.findByAsset(req.assetId).stream()
                    .map(e -> Map.of(
                        "seq", e.getSeq(), "type", e.getType(),
                        "prevHash", e.getPrevHash(), "eventHash", e.getEventHash(),
                        "bodyJson", e.getBodyJson()
                    )).toList());
                manifest.put("transfers", transferRepository.findByAssetIdOrderByCreatedAtDesc(req.assetId).stream()
                    .map(t -> Map.of("id", t.getId(), "state", t.getState(),
                        "fromUser", t.getFromUser(), "toUser", t.getToUser())).toList());
                manifest.put("evidence", evidenceRepository.findByAssetId(req.assetId).stream()
                    .map(e -> Map.of("id", e.getId(), "sha256", e.getSha256(), "mime", e.getMime())).toList());
            } else {
                manifest.put("assets", assetRepository.findByOrgId(req.orgId).stream()
                    .map(a -> Map.of("id", a.getId(), "tag", a.getTag(), "name", a.getName(),
                        "status", a.getStatus())).toList());
            }

            String manifestJson = MAPPER.writeValueAsString(manifest);
            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("manifest", manifestJson, "format", "custodymesh-export-v1"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Export failed: " + e.getMessage()));
        }
    }
}
