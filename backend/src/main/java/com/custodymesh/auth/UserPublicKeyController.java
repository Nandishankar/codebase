package com.custodymesh.auth;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** User signing key management endpoints. */
@RestController
@RequestMapping("/api/v1/me/keys")
public class UserPublicKeyController {

    private final UserPublicKeyRepository keyRepository;
    private final UserRepository userRepository;

    public UserPublicKeyController(UserPublicKeyRepository keyRepository,
                                   UserRepository userRepository) {
        this.keyRepository = keyRepository;
        this.userRepository = userRepository;
    }

    public record RegisterKeyRequest(UUID userId, String deviceLabel,
                                     String publicKey, String keyFingerprint) {
    }

    public record KeyDto(UUID id, UUID userId, String deviceLabel, String publicKey,
                         String keyFingerprint, String status) {
    }

    @GetMapping
    public ResponseEntity<List<KeyDto>> list() {
        return ResponseEntity.ok(keyRepository.findAll().stream()
            .map(k -> new KeyDto(k.getId(), k.getUserId(), k.getDeviceLabel(), k.getPublicKey(),
                k.getKeyFingerprint(), k.getStatus())).toList());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> register(@RequestBody RegisterKeyRequest req) {
        if (!userRepository.findById(req.userId).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
        }
        UserPublicKey key = new UserPublicKey(req.userId, req.deviceLabel, req.publicKey, req.keyFingerprint);
        key = keyRepository.save(key);
        return ResponseEntity.status(HttpStatus.CREATED).body(new KeyDto(key.getId(), key.getUserId(),
            key.getDeviceLabel(), key.getPublicKey(), key.getKeyFingerprint(), key.getStatus()));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> revoke(@PathVariable UUID id) {
        var key = keyRepository.findById(id);
        if (key.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        key.get().revoke();
        keyRepository.save(key.get());
        return ResponseEntity.ok(Map.of("message", "Key revoked"));
    }
}
