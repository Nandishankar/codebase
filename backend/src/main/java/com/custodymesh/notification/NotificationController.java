package com.custodymesh.notification;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public record NotificationDto(UUID id, UUID userId, UUID orgId, String type,
                                  String message, boolean read, String createdAt) {
    }

    @GetMapping("/me")
    public ResponseEntity<List<NotificationDto>> listForMe(@RequestParam UUID userId) {
        return ResponseEntity.ok(notificationService.listForUser(userId).stream()
            .map(this::toDto).toList());
    }

    @GetMapping("/me/unread")
    public ResponseEntity<Map<String, Long>> unread(@RequestParam UUID userId) {
        return ResponseEntity.ok(Map.of("unreadCount", notificationService.unreadCount(userId)));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable UUID id, @RequestParam UUID userId) {
        try {
            notificationService.markRead(id, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/me/read-all")
    public ResponseEntity<?> markAllRead(@RequestParam UUID userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.ok().build();
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(n.getId(), n.getUserId(), n.getOrgId(), n.getType(),
            n.getMessage(), n.isRead(),
            n.getCreatedAt() != null ? n.getCreatedAt().toString() : null);
    }
}
