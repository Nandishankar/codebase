package com.custodymesh.auth;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication endpoints: register, login, logout, current user.
 * Sessions are stored server-side in HttpOnly, Secure, SameSite cookies.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    public record RegisterRequest(String email, String fullName, String password) {
    }

    public record LoginRequest(String email, String password) {
    }

    public record UserDto(UUID id, String email, String fullName) {
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User user = authService.register(req.email, req.fullName, req.password);
            return ResponseEntity.status(HttpStatus.CREATED).body(new UserDto(user.getId(), user.getEmail(), user.getFullName()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpSession session) {
        var user = authService.authenticate(req.email, req.password);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid email or password"));
        }
        session.setAttribute("authUserId", user.get().getId());
        session.setMaxInactiveInterval(24 * 60 * 60);
        return ResponseEntity.ok(new UserDto(user.get().getId(), user.get().getEmail(), user.get().getFullName()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object userId = session.getAttribute("authUserId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        }
        var user = userRepository.findById((UUID) userId);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
        }
        return ResponseEntity.ok(new UserDto(user.get().getId(), user.get().getEmail(), user.get().getFullName()));
    }
}
