package com.custodymesh.admin;

import com.custodymesh.auth.UserRepository;
import com.custodymesh.asset.AssetRepository;
import com.custodymesh.conflict.ConflictRepository;
import com.custodymesh.dispute.DisputeRepository;
import com.custodymesh.org.OrganizationRepository;
import com.custodymesh.transfer.TransferRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final AssetRepository assetRepository;
    private final TransferRepository transferRepository;
    private final ConflictRepository conflictRepository;
    private final DisputeRepository disputeRepository;

    public AdminController(UserRepository userRepository,
                           OrganizationRepository organizationRepository,
                           AssetRepository assetRepository,
                           TransferRepository transferRepository,
                           ConflictRepository conflictRepository,
                           DisputeRepository disputeRepository) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.assetRepository = assetRepository;
        this.transferRepository = transferRepository;
        this.conflictRepository = conflictRepository;
        this.disputeRepository = disputeRepository;
    }

    public record OverviewDto(long users, long organizations, long assets,
                              long transfers, long openConflicts, long openDisputes) {
    }

    @GetMapping("/overview")
    public ResponseEntity<OverviewDto> overview() {
        return ResponseEntity.ok(new OverviewDto(
            userRepository.count(),
            organizationRepository.count(),
            assetRepository.count(),
            transferRepository.count(),
            conflictRepository.countByStatus("OPEN"),
            disputeRepository.countByStatus("OPEN")
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> users() {
        return ResponseEntity.ok(userRepository.findAll().stream()
            .map(u -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", u.getId());
                m.put("email", u.getEmail());
                m.put("fullName", u.getFullName());
                m.put("status", u.getStatus());
                m.put("platformAdmin", u.isPlatformAdmin());
                m.put("createdAt", u.getCreatedAt());
                return m;
            }).toList());
    }
}
