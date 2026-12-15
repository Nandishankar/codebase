package com.custodymesh.dispute;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/disputes")
public class DisputeController {

    private final DisputeService disputeService;

    public DisputeController(DisputeService disputeService) {
        this.disputeService = disputeService;
    }

    public record DisputeDto(UUID id, UUID orgId, UUID assetId, UUID filedBy, String reason,
                             String resolution, UUID resolvedBy, String resolvedAt,
                             String createdAt, String status) {
    }

    public record FileRequest(UUID orgId, UUID assetId, UUID filedBy, String reason) {
    }

    public record ResolveRequest(String resolution, String resolvedBy) {
    }

    @GetMapping("/org/{orgId}")
    public ResponseEntity<List<DisputeDto>> listByOrg(@PathVariable UUID orgId) {
        return ResponseEntity.ok(disputeService.listByOrg(orgId).stream()
            .map(this::toDto).toList());
    }

    @GetMapping("/org/{orgId}/open")
    public ResponseEntity<List<DisputeDto>> listOpenByOrg(@PathVariable UUID orgId) {
        return ResponseEntity.ok(disputeService.listOpenByOrg(orgId).stream()
            .map(this::toDto).toList());
    }

    @PostMapping
    public ResponseEntity<?> file(@RequestBody FileRequest req) {
        try {
            Dispute d = disputeService.file(req.orgId, req.assetId, req.filedBy, req.reason);
            return ResponseEntity.ok(toDto(d));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<?> resolve(@PathVariable UUID id,
                                     @RequestBody ResolveRequest req) {
        try {
            UUID resolvedBy = req.resolvedBy != null ? UUID.fromString(req.resolvedBy) : null;
            Dispute d = disputeService.resolve(id, req.resolution, resolvedBy);
            return ResponseEntity.ok(toDto(d));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable UUID id,
                                    @RequestBody ResolveRequest req) {
        try {
            UUID resolvedBy = req.resolvedBy != null ? UUID.fromString(req.resolvedBy) : null;
            Dispute d = disputeService.reject(id, req.resolution, resolvedBy);
            return ResponseEntity.ok(toDto(d));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private DisputeDto toDto(Dispute d) {
        return new DisputeDto(d.getId(), d.getOrgId(), d.getAssetId(), d.getFiledBy(),
            d.getReason(), d.getResolution(), d.getResolvedBy(),
            d.getResolvedAt() != null ? d.getResolvedAt().toString() : null,
            d.getCreatedAt() != null ? d.getCreatedAt().toString() : null,
            d.getStatus());
    }
}
