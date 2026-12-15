package com.custodymesh.org;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.custodymesh.auth.UserRepository;

/** Organization member management endpoints. */
@RestController
@RequestMapping("/api/v1/orgs/{orgId}/members")
public class OrganizationMemberController {

    private final OrganizationRepository orgRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;

    public OrganizationMemberController(OrganizationRepository orgRepository,
                                        OrganizationMemberRepository memberRepository,
                                        UserRepository userRepository) {
        this.orgRepository = orgRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    public record AddMemberRequest(UUID userId, String role) {
    }

    public record MemberDto(UUID id, UUID userId, String role, String status) {
    }

    @GetMapping
    public ResponseEntity<List<MemberDto>> list(@PathVariable UUID orgId) {
        return ResponseEntity.ok(memberRepository.findByOrgId(orgId).stream()
            .map(m -> new MemberDto(m.getId(), m.getUserId(), m.getRole(), m.getStatus())).toList());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> add(@PathVariable UUID orgId, @RequestBody AddMemberRequest req) {
        if (!orgRepository.findById(orgId).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Organization not found"));
        }
        if (!userRepository.findById(req.userId).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
        }
        OrganizationMember member = new OrganizationMember(orgId, req.userId, req.role);
        member = memberRepository.save(member);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MemberDto(member.getId(), member.getUserId(), member.getRole(), member.getStatus()));
    }
}
