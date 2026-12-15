package com.custodymesh.asset;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Asset registration and management endpoints. */
@RestController
@RequestMapping("/api/v1/assets")
public class AssetController {

    private final AssetRepository assetRepository;

    public AssetController(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    public record CreateAssetRequest(UUID orgId, String tag, String name, String serial,
                                     String category, String department, UUID custodianId) {
    }

    public record AssetDto(UUID id, UUID orgId, String tag, String name, String serial,
                           String category, String department, String status, UUID custodianId) {
    }

    @GetMapping
    public ResponseEntity<List<AssetDto>> list() {
        return ResponseEntity.ok(assetRepository.findAll().stream()
            .map(a -> new AssetDto(a.getId(), a.getOrgId(), a.getTag(), a.getName(), a.getSerial(),
                a.getCategory(), a.getDepartment(), a.getStatus(), a.getCustodianId())).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        return assetRepository.findById(id)
            .map(a -> ResponseEntity.ok(new AssetDto(a.getId(), a.getOrgId(), a.getTag(), a.getName(),
                a.getSerial(), a.getCategory(), a.getDepartment(), a.getStatus(), a.getCustodianId())))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody CreateAssetRequest req) {
        Asset asset = new Asset(req.orgId, req.tag, req.name, req.serial, req.category,
            req.department, req.custodianId);
        asset = assetRepository.save(asset);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AssetDto(asset.getId(), asset.getOrgId(),
            asset.getTag(), asset.getName(), asset.getSerial(), asset.getCategory(),
            asset.getDepartment(), asset.getStatus(), asset.getCustodianId()));
    }
}
