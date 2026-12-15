package com.custodymesh.sync;

import com.custodymesh.sync.SyncService.SyncOp;
import com.custodymesh.sync.SyncService.SyncResult;
import com.custodymesh.sync.SyncService.SyncSnapshot;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sync")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    public record PullRequest(UUID orgId, UUID assetId, String since) {
    }

    public record PushRequest(UUID orgId, List<SyncOp> ops) {
    }

    @PostMapping("/pull")
    @Transactional(readOnly = true)
    public ResponseEntity<?> pull(@RequestBody PullRequest req) {
        Instant since = req.since != null ? Instant.parse(req.since) : null;
        SyncSnapshot snap = syncService.pull(null, req.orgId, req.assetId, since);
        return ResponseEntity.ok(Map.of(
            "serverNow", snap.serverNow(),
            "assets", snap.assets(),
            "events", snap.events(),
            "transfers", snap.transfers(),
            "headSeqByAsset", snap.headSeqByAsset(),
            "headHashByAsset", snap.headHashByAsset()
        ));
    }

    @PostMapping("/push")
    @Transactional
    public ResponseEntity<?> push(@RequestBody PushRequest req) {
        SyncResult result = syncService.push(null, req.orgId, req.ops);
        return ResponseEntity.ok(Map.of(
            "applied", result.applied(),
            "rejected", result.rejected(),
            "conflicts", result.conflicts()
        ));
    }

    @PostMapping("/cursor")
    @Transactional
    public ResponseEntity<?> advanceCursor(@RequestBody Map<String, Object> body) {
        UUID userId = UUID.fromString((String) body.get("userId"));
        UUID orgId = UUID.fromString((String) body.get("orgId"));
        UUID assetId = body.containsKey("assetId") && body.get("assetId") != null
            ? UUID.fromString((String) body.get("assetId")) : null;
        Instant syncedAt = Instant.parse((String) body.get("syncedAt"));
        syncService.advanceCursor(userId, orgId, assetId, syncedAt);
        return ResponseEntity.ok(Map.of("status", "cursor advanced"));
    }
}
