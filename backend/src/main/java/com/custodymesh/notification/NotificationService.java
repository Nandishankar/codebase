package com.custodymesh.notification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Notification service: in-app notifications for users (conflict alerts,
 * dispute updates, transfer state changes).
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification create(UUID userId, UUID orgId, String type, String message) {
        Notification n = new Notification(userId, orgId, type, message);
        return notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<Notification> listForUser(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> listUnreadForUser(UUID userId) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public Notification markRead(UUID id, UUID userId) {
        Notification n = notificationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + id));
        if (!n.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Not your notification");
        }
        n.setRead(true);
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAllRead(UUID userId) {
        for (Notification n : notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)) {
            n.setRead(true);
        }
    }
}
