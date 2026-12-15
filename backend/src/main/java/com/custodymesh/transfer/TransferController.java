package com.custodymesh.transfer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Transfer (handoff) endpoints. */
@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    public record CreateOfferRequest(UUID orgId, UUID assetId, UUID fromUser, UUID toUser,
                                     String offerJson, String senderSig) {
    }

    public record AcceptRequest(String acceptanceJson, String receiverSig) {
    }

    public record RejectRequest(String reason) {
    }

    public record TransferDto(UUID id, UUID orgId, UUID assetId, UUID fromUser, UUID toUser,
                              String state, String offerJson, String senderSig) {
    }

    @PostMapping("/offer")
    @Transactional
    public ResponseEntity<?> createOffer(@RequestBody CreateOfferRequest req) {
        try {
            Transfer t = transferService.createOffer(req.orgId, req.assetId, req.fromUser,
                req.toUser, req.offerJson, req.senderSig);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(t));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/accept")
    @Transactional
    public ResponseEntity<?> accept(@PathVariable UUID id, @RequestBody AcceptRequest req) {
        try {
            Transfer t = transferService.accept(id, req.acceptanceJson, req.receiverSig);
            return ResponseEntity.ok(toDto(t));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/reject")
    @Transactional
    public ResponseEntity<?> reject(@PathVariable UUID id, @RequestBody RejectRequest req) {
        try {
            Transfer t = transferService.reject(id, req.reason);
            return ResponseEntity.ok(toDto(t));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cancel")
    @Transactional
    public ResponseEntity<?> cancel(@PathVariable UUID id) {
        try {
            Transfer t = transferService.cancel(id);
            return ResponseEntity.ok(toDto(t));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(toDto(transferService.findById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<TransferDto>> listByAsset(@PathVariable UUID assetId) {
        return ResponseEntity.ok(transferService.findByAsset(assetId).stream()
            .map(this::toDto).toList());
    }

    @GetMapping("/pending/{userId}")
    public ResponseEntity<List<TransferDto>> pendingForUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(transferService.findPendingForUser(userId).stream()
            .map(this::toDto).toList());
    }

    private TransferDto toDto(Transfer t) {
        return new TransferDto(t.getId(), t.getOrgId(), t.getAssetId(), t.getFromUser(),
            t.getToUser(), t.getState(), t.getOfferJson(), t.getSenderSig());
    }
}
