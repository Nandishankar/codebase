package com.custodymesh.conflict;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/conflicts")
public class ConflictController {

    private final ConflictService conflictService;

    public ConflictController(ConflictService conflictService) {
        this.conflictService = conflictService;
    }

    public record ConflictDto(UUID id, UUID orgId, UUID assetId, String type,
                              long serverHeadSeq, String serverHeadHash,
                              Long clientHeadSeq, String clientHeadHash,
                              String resolution, UUID resolvedBy, String resolvedAt,
                              String createdAt, String status) {
    }

    @GetMapping("/org/{orgId}")
    public ResponseEntity<List<ConflictDto>> listByOrg(@PathVariable UUID orgId) {
        return ResponseEntity.ok(conflictService.listByOrg(orgId).stream()
            .map(this::toDto).toList());
    }

    @GetMapping("/org/{orgId}/open")
    public ResponseEntity<List<ConflictDto>> listOpenByOrg(@PathVariable UUID orgId) {
        return ResponseEntity.ok(conflictService.listOpenByOrg(orgId).stream()
            .map(this::toDto).toList());
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<?> resolve(@PathVariable UUID id,
                                     @RequestBody Map<String, Object> body) {
        try {
            String resolution = (String) body.get("resolution");
            String resolvedByStr = (String) body.get("resolvedBy");
            UUID resolvedBy = resolvedByStr != null ? UUID.fromString(resolvedByStr) : null;
            Conflict c = conflictService.resolve(id, resolution, resolvedBy);
            return ResponseEntity.ok(toDto(c));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private ConflictDto toDto(Conflict c) {
        return new ConflictDto(c.getId(), c.getOrgId(), c.getAssetId(), c.getType(),
            c.getServerHeadSeq(), c.getServerHeadHash(), c.getClientHeadSeq(),
            c.getClientHeadHash(), c.getResolution(), c.getResolvedBy(),
            c.getResolvedAt() != null ? c.getResolvedAt().toString() : null,
            c.getCreatedAt() != null ? c.getCreatedAt().toString() : null,
            c.getStatus());
    }
}
