package com.custodymesh.sync;

import com.custodymesh.asset.Asset;
import com.custodymesh.asset.AssetRepository;
import com.custodymesh.conflict.Conflict;
import com.custodymesh.conflict.ConflictRepository;
import com.custodymesh.ledger.CustodyEvent;
import com.custodymesh.ledger.CustodyEventRepository;
import com.custodymesh.transfer.Transfer;
import com.custodymesh.transfer.TransferRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sync service: incremental pull for offline clients and idempotent push of
 * offline operations, with conflict detection against the current asset head.
 */
@Service
public class SyncService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final SyncRecordRepository syncRecordRepository;
    private final AssetRepository assetRepository;
    private final CustodyEventRepository custodyEventRepository;
    private final TransferRepository transferRepository;
    private final ConflictRepository conflictRepository;

    public SyncService(SyncRecordRepository syncRecordRepository,
                       AssetRepository assetRepository,
                       CustodyEventRepository custodyEventRepository,
                       TransferRepository transferRepository,
                       ConflictRepository conflictRepository) {
        this.syncRecordRepository = syncRecordRepository;
        this.assetRepository = assetRepository;
        this.custodyEventRepository = custodyEventRepository;
        this.transferRepository = transferRepository;
        this.conflictRepository = conflictRepository;
    }

    public record SyncSnapshot(
        Instant serverNow,
        List<Map<String, Object>> assets,
        List<Map<String, Object>> events,
        List<Map<String, Object>> transfers,
        Map<UUID, Long> headSeqByAsset,
        Map<UUID, String> headHashByAsset
    ) {
    }

    public record SyncOp(String type, UUID assetId, UUID transferId,
                         Long baseHeadSeq, String baseHeadHash,
                         Map<String, Object> payload) {
    }

    public record SyncResult(
        List<Map<String, Object>> applied,
        List<Map<String, Object>> rejected,
        List<Map<String, Object>> conflicts
    ) {
    }

    @Transactional(readOnly = true)
    public SyncSnapshot pull(UUID userId, UUID orgId, UUID assetId, Instant since) {
        Instant serverNow = Instant.now();
        Instant effectiveSince = since != null ? since : Instant.EPOCH;

        List<Map<String, Object>> assets = new ArrayList<>();
        List<Map<String, Object>> events = new ArrayList<>();
        List<Map<String, Object>> transfers = new ArrayList<>();
        Map<UUID, Long> headSeqByAsset = new LinkedHashMap<>();
        Map<UUID, String> headHashByAsset = new LinkedHashMap<>();

        List<Asset> assetList;
        if (assetId != null) {
            assetList = assetRepository.findById(assetId)
                .filter(a -> a.getOrgId().equals(orgId))
                .map(List::of).orElse(List.of());
        } else {
            assetList = assetRepository.findByOrgId(orgId);
        }

        for (Asset a : assetList) {
            assets.add(Map.of(
                "id", a.getId(), "orgId", a.getOrgId(), "tag", a.getTag(),
                "name", a.getName(), "status", a.getStatus(),
                "headSeq", a.getHeadSeq(), "headHash", a.getHeadHash(),
                "updatedAt", a.getCreatedAt()
            ));
            headSeqByAsset.put(a.getId(), a.getHeadSeq());
            headHashByAsset.put(a.getId(), a.getHeadHash());
        }

        for (UUID aid : headSeqByAsset.keySet()) {
            for (CustodyEvent e : custodyEventRepository.findByAssetIdOrderBySeqAsc(aid)) {
                if (e.getReceivedAt().isAfter(effectiveSince)) {
                    events.add(Map.of(
                        "id", e.getId(), "assetId", e.getAssetId(), "seq", e.getSeq(),
                        "type", e.getType(), "prevHash", e.getPrevHash(),
                        "eventHash", e.getEventHash(), "bodyJson", e.getBodyJson(),
                        "receivedAt", e.getReceivedAt()
                    ));
                }
            }
            for (Transfer t : transferRepository.findByAssetIdOrderByCreatedAtDesc(aid)) {
                if (t.getUpdatedAt().isAfter(effectiveSince)) {
                    transfers.add(Map.of(
                        "id", t.getId(), "assetId", t.getAssetId(), "fromUser", t.getFromUser(),
                        "toUser", t.getToUser(), "state", t.getState(),
                        "createdAt", t.getCreatedAt(), "updatedAt", t.getUpdatedAt()
                    ));
                }
            }
        }

        return new SyncSnapshot(serverNow, assets, events, transfers, headSeqByAsset, headHashByAsset);
    }

    @Transactional
    public SyncResult push(UUID userId, UUID orgId, List<SyncOp> ops) {
        List<Map<String, Object>> applied = new ArrayList<>();
        List<Map<String, Object>> rejected = new ArrayList<>();
        List<Map<String, Object>> conflicts = new ArrayList<>();

        for (SyncOp op : ops) {
            UUID assetId = op.assetId();
            if (assetId == null) {
                rejected.add(Map.of("op", op.type(), "reason", "assetId required"));
                continue;
            }

            Optional<Asset> assetOpt = assetRepository.findById(assetId)
                .filter(a -> a.getOrgId().equals(orgId));
            if (assetOpt.isEmpty()) {
                rejected.add(Map.of("op", op.type(), "assetId", assetId, "reason", "asset not found"));
                continue;
            }
            Asset asset = assetOpt.get();

            // Conflict detection: compare client's base head against server head
            boolean headDiverged = (op.baseHeadSeq() != null && op.baseHeadSeq() != asset.getHeadSeq())
                || (op.baseHeadHash() != null && !op.baseHeadHash().equals(asset.getHeadHash()));

            if (headDiverged) {
                Conflict c = conflictRepository.save(new Conflict(orgId, assetId, "HEAD_DIVERGED",
                    asset.getHeadSeq(), asset.getHeadHash(),
                    op.baseHeadSeq(), op.baseHeadHash()));
                conflicts.add(Map.of(
                    "op", op.type(), "assetId", assetId, "conflictId", c.getId(),
                    "serverHeadSeq", asset.getHeadSeq(), "serverHeadHash", asset.getHeadHash(),
                    "clientBaseHeadSeq", op.baseHeadSeq(), "clientBaseHeadHash", op.baseHeadHash(),
                    "reason", "asset head diverged since client last synced"
                ));
                continue;
            }

            switch (op.type()) {
                case "APPEND_EVENT" -> {
                    String type = (String) op.payload().get("type");
                    String bodyJson = (String) op.payload().get("bodyJson");
                    long nextSeq = asset.getHeadSeq() + 1;
                    String prevHash = asset.getHeadHash() != null ? asset.getHeadHash()
                        : "0000000000000000000000000000000000000000000000000000000000000000";
                    String eventHash = computeEventHash(type, bodyJson, prevHash, nextSeq);
                    CustodyEvent event = new CustodyEvent(orgId, assetId, nextSeq, type,
                        prevHash, eventHash, bodyJson);
                    custodyEventRepository.save(event);
                    asset.setHeadSeq(nextSeq);
                    asset.setHeadHash(eventHash);
                    assetRepository.save(asset);
                    applied.add(Map.of("op", "APPEND_EVENT", "assetId", assetId,
                        "seq", nextSeq, "eventHash", eventHash));
                }
                case "UPDATE_HEAD" -> {
                    Long seq = Long.valueOf(op.payload().get("headSeq").toString());
                    String hash = (String) op.payload().get("headHash");
                    asset.setHeadSeq(seq);
                    asset.setHeadHash(hash);
                    assetRepository.save(asset);
                    applied.add(Map.of("op", "UPDATE_HEAD", "assetId", assetId,
                        "headSeq", seq, "headHash", hash));
                }
                default -> rejected.add(Map.of("op", op.type(), "reason", "unsupported op type"));
            }
        }

        return new SyncResult(applied, rejected, conflicts);
    }

    private String computeEventHash(String type, String bodyJson, String prevHash, long seq) {
        String payload = String.format("%s|%s|%s|%d", type, bodyJson, prevHash, seq);
        return com.custodymesh.crypto.Hashing.sha256Hex(payload);
    }

    @Transactional
    public void advanceCursor(UUID userId, UUID orgId, UUID assetId, Instant syncedAt) {
        SyncRecord record = syncRecordRepository.findByUserIdAndOrgIdAndAssetId(userId, orgId, assetId)
            .orElseGet(() -> new SyncRecord(userId, orgId, assetId, syncedAt));
        record.setLastSyncedAt(syncedAt);
        syncRecordRepository.save(record);
    }

    public Optional<SyncRecord> getCursor(UUID userId, UUID orgId, UUID assetId) {
        return syncRecordRepository.findByUserIdAndOrgIdAndAssetId(userId, orgId, assetId);
    }
}
