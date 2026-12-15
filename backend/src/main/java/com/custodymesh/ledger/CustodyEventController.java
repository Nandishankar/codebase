package com.custodymesh.ledger;

import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Custody ledger endpoints (read-only — events are append-only). */
@RestController
@RequestMapping("/api/v1/ledger")
public class CustodyEventController {

    private final CustodyEventService custodyEventService;

    public CustodyEventController(CustodyEventService custodyEventService) {
        this.custodyEventService = custodyEventService;
    }

    public record EventDto(UUID id, UUID orgId, UUID assetId, long seq, String type,
                           String prevHash, String eventHash, String bodyJson, String receivedAt) {
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<EventDto>> history(@PathVariable UUID assetId) {
        return ResponseEntity.ok(custodyEventService.findByAsset(assetId).stream()
            .map(this::toDto).toList());
    }

    private EventDto toDto(CustodyEvent e) {
        return new EventDto(e.getId(), e.getOrgId(), e.getAssetId(), e.getSeq(), e.getType(),
            e.getPrevHash(), e.getEventHash(), e.getBodyJson(),
            e.getReceivedAt() != null ? e.getReceivedAt().toString() : null);
    }
}
