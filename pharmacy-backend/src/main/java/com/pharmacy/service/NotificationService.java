package com.pharmacy.service;

import com.pharmacy.dto.WebSocketMessage;
import com.pharmacy.entity.Notification;
import com.pharmacy.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for sending and managing notifications.
 * Handles WebSocket messages and notification persistence.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationRepository notificationRepository;

    // Notification Topics
    private static final String INVENTORY_ALERTS_TOPIC = "/topic/inventory-alerts";
    private static final String ORDER_UPDATES_TOPIC = "/topic/order-updates";
    private static final String ADMIN_NOTIFICATIONS_TOPIC = "/topic/admin-notifications";
    private static final String SYSTEM_ALERTS_TOPIC = "/topic/system-alerts";

    /**
     * Send an inventory alert notification to all connected clients
     */
    public void sendInventoryAlert(Long drugId, Long pharmacyId, String message, 
                                   WebSocketMessage.Severity severity) {
        log.info("Sending inventory alert for drug: {} in pharmacy: {}", drugId, pharmacyId);
        
        WebSocketMessage notification = WebSocketMessage.inventoryAlert(
            drugId, pharmacyId, message, severity
        );
        
        try {
            messagingTemplate.convertAndSend(INVENTORY_ALERTS_TOPIC, notification);
            persistNotification(notification, "INVENTORY_ALERT", severity, null, drugId, pharmacyId);
        } catch (Exception e) {
            log.error("Error sending inventory alert", e);
            persistNotification(notification, "INVENTORY_ALERT", severity, null, drugId, pharmacyId);
        }
    }

    /**
     * Send an order status update notification
     */
    public void sendOrderStatusUpdate(Long orderId, String message, 
                                     WebSocketMessage.Severity severity, Long targetUserId) {
        log.info("Sending order status update for order: {}", orderId);
        
        WebSocketMessage notification = WebSocketMessage.orderStatus(
            orderId, message, severity
        );
        notification.setTargetUserId(targetUserId);
        
        try {
            if (targetUserId != null) {
                // Send to specific user's private queue
                messagingTemplate.convertAndSendToUser(
                    targetUserId.toString(),
                    "/queue/notifications",
                    notification
                );
            } else {
                // Broadcast to all users
                messagingTemplate.convertAndSend(ORDER_UPDATES_TOPIC, notification);
            }
            
            persistNotification(notification, "ORDER_STATUS", severity, targetUserId, null, null, orderId);
        } catch (Exception e) {
            log.error("Error sending order status update for order: {}", orderId, e);
            persistNotification(notification, "ORDER_STATUS", severity, targetUserId, null, null, orderId);
        }
    }

    /**
     * Send an admin notification to all admin users
     */
    public void sendAdminNotification(String message, WebSocketMessage.Severity severity) {
        log.info("Sending admin notification: {}", message);
        
        WebSocketMessage notification = WebSocketMessage.adminNotification(message, severity);
        
        try {
            messagingTemplate.convertAndSend(ADMIN_NOTIFICATIONS_TOPIC, notification);
            persistNotification(notification, "ADMIN_NOTIFICATION", severity, null, null, null);
        } catch (Exception e) {
            log.error("Error sending admin notification", e);
            persistNotification(notification, "ADMIN_NOTIFICATION", severity, null, null, null);
        }
    }

    /**
     * Send a system alert to all connected clients
     */
    public void sendSystemAlert(String message, WebSocketMessage.Severity severity) {
        log.info("Sending system alert: {}", message);
        
        WebSocketMessage notification = WebSocketMessage.builder()
            .messageType(WebSocketMessage.MessageType.SYSTEM_ALERT)
            .severity(severity)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
        
        try {
            messagingTemplate.convertAndSend(SYSTEM_ALERTS_TOPIC, notification);
            persistNotification(notification, "SYSTEM_ALERT", severity, null, null, null);
        } catch (Exception e) {
            log.error("Error sending system alert", e);
            persistNotification(notification, "SYSTEM_ALERT", severity, null, null, null);
        }
    }

    /**
     * Send stock warning notification
     */
    public void sendStockWarning(Long drugId, Long pharmacyId, String message, 
                                 WebSocketMessage.Severity severity) {
        log.info("Sending stock warning for drug: {} in pharmacy: {}", drugId, pharmacyId);
        
        WebSocketMessage notification = WebSocketMessage.builder()
            .messageType(WebSocketMessage.MessageType.STOCK_WARNING)
            .severity(severity)
            .drugId(drugId)
            .pharmacyId(pharmacyId)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
        
        try {
            messagingTemplate.convertAndSend(INVENTORY_ALERTS_TOPIC, notification);
            persistNotification(notification, "STOCK_WARNING", severity, null, drugId, pharmacyId);
        } catch (Exception e) {
            log.error("Error sending stock warning", e);
            persistNotification(notification, "STOCK_WARNING", severity, null, drugId, pharmacyId);
        }
    }

    /**
     * Send delivery update notification
     */
    public void sendDeliveryUpdate(Long orderId, String message, 
                                   WebSocketMessage.Severity severity, Long targetUserId) {
        log.info("Sending delivery update for order: {}", orderId);
        
        WebSocketMessage notification = WebSocketMessage.builder()
            .messageType(WebSocketMessage.MessageType.DELIVERY_UPDATE)
            .severity(severity)
            .orderId(orderId)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
        notification.setTargetUserId(targetUserId);
        
        try {
            if (targetUserId != null) {
                messagingTemplate.convertAndSendToUser(
                    targetUserId.toString(),
                    "/queue/notifications",
                    notification
                );
            } else {
                messagingTemplate.convertAndSend(ORDER_UPDATES_TOPIC, notification);
            }
            
            persistNotification(notification, "DELIVERY_UPDATE", severity, targetUserId, null, null, orderId);
        } catch (Exception e) {
            log.error("Error sending delivery update for order: {}", orderId, e);
            persistNotification(notification, "DELIVERY_UPDATE", severity, targetUserId, null, null, orderId);
        }
    }

    /**
     * Send auto-reorder event notification to admins
     */
    public void sendAutoReorderNotification(com.pharmacy.dto.AutoReorderEvent event) {
        log.info("Sending auto-reorder notification: {} for order {}", event.getEventType(), event.getOrderId());
        
        try {
            messagingTemplate.convertAndSend(ADMIN_NOTIFICATIONS_TOPIC, event);
            
            // Persist to notification history
            Notification notification = Notification.builder()
                .messageType("AUTO_REORDER")
                .content(event.getMessage())
                .severity(event.getSeverity())
                .drugId(event.getDrugId())
                .pharmacyId(event.getPharmacyId())
                .orderId(event.getOrderId())
                .readStatus(false)
                .build();
            
            notificationRepository.save(notification);
            log.debug("Auto-reorder notification persisted");
            
        } catch (Exception e) {
            log.error("Error sending auto-reorder notification", e);
        }
    }

    /**
     * Persist notification to database for history and audit
     */
    private void persistNotification(WebSocketMessage message, String messageType, 
                                    WebSocketMessage.Severity severity, Long targetUserId,
                                    Long drugId, Long pharmacyId) {
        persistNotification(message, messageType, severity, targetUserId, drugId, pharmacyId, null);
    }

    /**
     * Persist notification to database for history and audit
     */
    private void persistNotification(WebSocketMessage message, String messageType, 
                                    WebSocketMessage.Severity severity, Long targetUserId,
                                    Long drugId, Long pharmacyId, Long orderId) {
        try {
            Notification notification = Notification.builder()
                .messageType(messageType)
                .content(message.getMessage())
                .severity(severity.name())
                .sourceUserId(message.getSourceUserId())
                .targetUserId(targetUserId)
                .drugId(drugId)
                .pharmacyId(pharmacyId)
                .orderId(orderId)
                .readStatus(false)
                .build();
            
            notificationRepository.save(notification);
            log.debug("Notification persisted: type={}, id={}", messageType, notification.getId());
        } catch (Exception e) {
            log.error("Failed to persist notification", e);
        }
    }

    /**
     * Get recent notifications for a user
     */
    @Transactional(readOnly = true)
    public List<Notification> getRecentNotifications(Long userId, int limit) {
        log.debug("Fetching recent notifications for user: {}", userId);
        return notificationRepository.findByTargetUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(limit)
                .toList();
    }

    /**
     * Get unread notifications for a user
     */
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long userId) {
        log.debug("Fetching unread notifications for user: {}", userId);
        return notificationRepository.findByTargetUserIdAndReadStatusFalseOrderByCreatedAtDesc(userId);
    }

    /**
     * Mark notification as read
     */
    public void markAsRead(Long notificationId) {
        log.debug("Marking notification as read: {}", notificationId);
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setReadStatus(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
            log.debug("Notification marked as read: {}", notificationId);
        });
    }

    /**
     * Mark all notifications as read for a user
     */
    public void markAllAsRead(Long userId) {
        log.info("Marking all notifications as read for user: {}", userId);
        List<Notification> unread = notificationRepository.findByTargetUserIdAndReadStatusFalseOrderByCreatedAtDesc(userId);
        unread.forEach(notification -> {
            notification.setReadStatus(true);
            notification.setReadAt(LocalDateTime.now());
        });
        notificationRepository.saveAll(unread);
        log.info("Marked {} notifications as read for user: {}", unread.size(), userId);
    }

    /**
     * Get notification history
     */
    @Transactional(readOnly = true)
    public List<Notification> getNotificationHistory(Long userId, int limit) {
        log.debug("Fetching notification history for user: {}", userId);
        return notificationRepository.findByTargetUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .limit(limit)
                .toList();
    }

    /**
     * Delete old notifications (older than specified days)
     */
    @Transactional
    public void deleteOldNotifications(int daysOld) {
        log.info("Deleting notifications older than {} days", daysOld);
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        int deletedCount = notificationRepository.deleteByCreatedAtBefore(cutoffDate);
        log.info("Deleted {} old notifications", deletedCount);
    }
}
