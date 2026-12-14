package com.custodymesh.auth;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPublicKeyRepository extends JpaRepository<UserPublicKey, UUID> {
    List<UserPublicKey> findByUserIdAndStatus(UUID userId, String status);
    List<UserPublicKey> findByUserId(UUID userId);
}
