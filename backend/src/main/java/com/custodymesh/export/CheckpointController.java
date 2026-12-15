package com.custodymesh.export;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Checkpoint endpoints: signed snapshots of asset heads. */
@RestController
@RequestMapping("/api/v1/checkpoints")
public class CheckpointController {

    private final CheckpointService checkpointService;

    public CheckpointController(CheckpointService checkpointService) {
        this.checkpointService = checkpointService;
    }

    public record CreateRequest(UUID orgId, String signedBy, String signature) {
    }

    public record CheckpointDto(UUID id, UUID orgId, String bodyJson, String signature, String createdAt) {
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody CreateRequest req) {
        try {
            Checkpoint c = checkpointService.create(req.orgId, req.signedBy, req.signature);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(c));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/org/{orgId}")
    public ResponseEntity<List<CheckpointDto>> listByOrg(@PathVariable UUID orgId) {
        return ResponseEntity.ok(checkpointService.listByOrg(orgId).stream()
            .map(this::toDto).toList());
    }

    private CheckpointDto toDto(Checkpoint c) {
        return new CheckpointDto(c.getId(), c.getOrgId(), c.getBodyJson(), c.getSignature(),
            c.getCreatedAt() != null ? c.getCreatedAt().toString() : null);
    }
}
