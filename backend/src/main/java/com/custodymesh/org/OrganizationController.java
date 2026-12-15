package com.custodymesh.org;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Organization management endpoints. */
@RestController
@RequestMapping("/api/v1/orgs")
public class OrganizationController {

    private final OrganizationRepository orgRepository;

    public OrganizationController(OrganizationRepository orgRepository) {
        this.orgRepository = orgRepository;
    }

    public record CreateOrgRequest(String name, String slug) {
    }

    public record OrgDto(UUID id, String name, String slug) {
    }

    @GetMapping
    public ResponseEntity<List<OrgDto>> list() {
        return ResponseEntity.ok(orgRepository.findAll().stream()
            .map(o -> new OrgDto(o.getId(), o.getName(), o.getSlug())).toList());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody CreateOrgRequest req) {
        if (orgRepository.findBySlug(req.slug).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Slug already taken"));
        }
        Organization org = new Organization(req.name, req.slug);
        org = orgRepository.save(org);
        return ResponseEntity.status(HttpStatus.CREATED).body(new OrgDto(org.getId(), org.getName(), org.getSlug()));
    }
}
