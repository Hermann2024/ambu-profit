package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.Notification;
import com.profitambu.cpam.persistence.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(String tenantId, String type, String subject, String message) {
        Notification notification = new Notification(tenantId, type, subject, message);
        return notificationRepository.save(notification);
    }

    public Notification scheduleNotification(String tenantId, String type, String subject, String message, LocalDateTime scheduledAt) {
        Notification notification = new Notification(tenantId, type, subject, message);
        notification.setScheduledAt(scheduledAt);
        return notificationRepository.save(notification);
    }

    public Notification sendNotification(Long notificationId) {
        var notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            Notification n = notification.get();
            n.setStatus("SENT");
            n.setSentAt(LocalDateTime.now());
            // TODO: Actual send via email/SMS service
            return notificationRepository.save(n);
        }
        throw new RuntimeException("Notification not found");
    }

    public List<Notification> getPendingNotifications() {
        return notificationRepository.findByStatus("PENDING");
    }

    public List<Notification> getNotificationsByTenant(String tenantId) {
        return notificationRepository.findByTenantId(tenantId);
    }
}