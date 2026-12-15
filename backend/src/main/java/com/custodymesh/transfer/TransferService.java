package com.custodymesh.transfer;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.custodymesh.ledger.CustodyEventService;

/**
 * Transfer lifecycle service.
 * Creates signed offers, processes acceptance/rejection/cancellation,
 * and appends custody ledger events for each state change.
 */
@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final CustodyEventService custodyEventService;

    public TransferService(TransferRepository transferRepository,
                           CustodyEventService custodyEventService) {
        this.transferRepository = transferRepository;
        this.custodyEventService = custodyEventService;
    }

    @Transactional
    public Transfer createOffer(UUID orgId, UUID assetId, UUID fromUser, UUID toUser,
                                String offerJson, String senderSig) {
        Transfer transfer = new Transfer(orgId, assetId, fromUser, toUser,
            offerJson, senderSig, Instant.now().plusSeconds(86400));
        transfer = transferRepository.save(transfer);
        custodyEventService.append(orgId, assetId, "OFFER_CREATED",
            offerJson, transfer.getId());
        return transfer;
    }

    @Transactional
    public Transfer accept(UUID transferId, String acceptanceJson, String receiverSig) {
        Transfer transfer = transferRepository.findById(transferId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer not found"));
        if (!"PENDING_ACCEPTANCE".equals(transfer.getState())) {
            throw new IllegalArgumentException("Transfer not in PENDING_ACCEPTANCE state");
        }
        transfer.setState("COMPLETED");
        transfer = transferRepository.save(transfer);
        custodyEventService.append(transfer.getOrgId(), transfer.getAssetId(), "OFFER_ACCEPTED",
            acceptanceJson, transfer.getId());
        return transfer;
    }

    @Transactional
    public Transfer reject(UUID transferId, String reason) {
        Transfer transfer = transferRepository.findById(transferId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer not found"));
        if (!"PENDING_ACCEPTANCE".equals(transfer.getState())) {
            throw new IllegalArgumentException("Transfer not in PENDING_ACCEPTANCE state");
        }
        transfer.setState("REJECTED");
        transfer = transferRepository.save(transfer);
        custodyEventService.append(transfer.getOrgId(), transfer.getAssetId(), "OFFER_REJECTED",
            Map.of("reason", reason), transfer.getId());
        return transfer;
    }

    @Transactional
    public Transfer cancel(UUID transferId) {
        Transfer transfer = transferRepository.findById(transferId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer not found"));
        if (!"PENDING_ACCEPTANCE".equals(transfer.getState())) {
            throw new IllegalArgumentException("Transfer not in PENDING_ACCEPTANCE state");
        }
        transfer.setState("CANCELLED");
        transfer = transferRepository.save(transfer);
        custodyEventService.append(transfer.getOrgId(), transfer.getAssetId(), "OFFER_CANCELLED",
            Map.of(), transfer.getId());
        return transfer;
    }

    public List<Transfer> findByAsset(UUID assetId) {
        return transferRepository.findByAssetIdOrderByCreatedAtDesc(assetId);
    }

    public List<Transfer> findPendingForUser(UUID userId) {
        return transferRepository.findByToUserAndState(userId, "PENDING_ACCEPTANCE");
    }

    public Transfer findById(UUID id) {
        return transferRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Transfer not found"));
    }
}
