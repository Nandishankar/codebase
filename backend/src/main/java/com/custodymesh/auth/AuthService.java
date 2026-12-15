package com.custodymesh.auth;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication service: registration, login, logout, current-user lookup.
 * Passwords are hashed with Argon2id; sessions are HttpOnly cookie-backed.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User register(String email, String fullName, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User(null, email, fullName, Argon2idPasswordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            return Optional.empty();
        }
        if (!Argon2idPasswordEncoder.matches(rawPassword, user.get().getPasswordHash())) {
            return Optional.empty();
        }
        return user;
    }
}
