package com.pharmacy.controller;

import com.pharmacy.dto.WebSocketMessage;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.entity.Notification;
import com.pharmacy.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Controller for handling notifications via REST API and WebSocket.
 * Provides endpoints for sending, retrieving, and managing notifications.
 */
@Slf4j
@RestController
@RequestMapping("/v1/notifications")
@RequiredArgsConstructor
@Validated
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Send an inventory alert notification (admin only)
     */
    @PostMapping("/send/inventory-alert")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> sendInventoryAlert(
            @Valid @RequestBody WebSocketMessage.Severity severity,
            @RequestParam @NotNull Long drugId,
            @RequestParam @NotNull Long pharmacyId,
            @RequestParam @NotNull String message) {
        
        log.info("Sending inventory alert - drug: {}, pharmacy: {}", drugId, pharmacyId);
        
        try {
            notificationService.sendInventoryAlert(drugId, pharmacyId, message, severity);
            return ResponseEntity.ok(ApiResponse.ok("Inventory alert sent successfully"));
        } catch (Exception e) {
            log.error("Error sending inventory alert", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send inventory alert"));
        }
    }

    /**
     * Send an order status update notification (admin only)
     */
    @PostMapping("/send/order-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> sendOrderStatus(
            @RequestParam @NotNull Long orderId,
            @RequestParam @NotNull String message,
            @RequestParam @NotNull WebSocketMessage.Severity severity,
            @RequestParam(required = false) Long targetUserId) {
        
        log.info("Sending order status update - order: {}", orderId);
        
        try {
            notificationService.sendOrderStatusUpdate(orderId, message, severity, targetUserId);
            return ResponseEntity.ok(ApiResponse.ok("Order status notification sent successfully"));
        } catch (Exception e) {
            log.error("Error sending order status notification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send order status notification"));
        }
    }

    /**
     * Send a system/admin notification (admin only)
     */
    @PostMapping("/send/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> sendAdminNotification(
            @RequestParam @NotNull String message,
            @RequestParam @NotNull WebSocketMessage.Severity severity) {
        
        log.info("Sending admin notification");
        
        try {
            notificationService.sendAdminNotification(message, severity);
            return ResponseEntity.ok(ApiResponse.ok("Admin notification sent successfully"));
        } catch (Exception e) {
            log.error("Error sending admin notification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send admin notification"));
        }
    }

    /**
     * Send a system alert (admin only)
     */
    @PostMapping("/send/system-alert")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> sendSystemAlert(
            @RequestParam @NotNull String message,
            @RequestParam @NotNull WebSocketMessage.Severity severity) {
        
        log.info("Sending system alert");
        
        try {
            notificationService.sendSystemAlert(message, severity);
            return ResponseEntity.ok(ApiResponse.ok("System alert sent successfully"));
        } catch (Exception e) {
            log.error("Error sending system alert", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send system alert"));
        }
    }

    /**
     * Get recent notifications for the current user
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotificationHistory(
            @RequestParam(defaultValue = "50") int limit,
            Authentication authentication) {
        
        try {
            // In a real scenario, extract user ID from authentication
            // This is a simplified example
            Long userId = extractUserIdFromAuth(authentication);
            List<Notification> notifications = notificationService.getNotificationHistory(userId, limit);
            return ResponseEntity.ok(ApiResponse.ok(notifications, "Notification history retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving notification history", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve notification history"));
        }
    }

    /**
     * Get unread notifications for the current user
     */
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<Notification>>> getUnreadNotifications(Authentication authentication) {
        try {
            Long userId = extractUserIdFromAuth(authentication);
            List<Notification> notifications = notificationService.getUnreadNotifications(userId);
            return ResponseEntity.ok(ApiResponse.ok(notifications, "Unread notifications retrieved"));
        } catch (Exception e) {
            log.error("Error retrieving unread notifications", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve unread notifications"));
        }
    }

    /**
     * Mark a notification as read
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<String>> markAsRead(@PathVariable @NotNull Long notificationId) {
        try {
            notificationService.markAsRead(notificationId);
            return ResponseEntity.ok(ApiResponse.ok("Notification marked as read"));
        } catch (Exception e) {
            log.error("Error marking notification as read", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to mark notification as read"));
        }
    }

    /**
     * Mark all notifications as read for the current user
     */
    @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(Authentication authentication) {
        try {
            Long userId = extractUserIdFromAuth(authentication);
            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read"));
        } catch (Exception e) {
            log.error("Error marking all notifications as read", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to mark all notifications as read"));
        }
    }

    /**
     * WebSocket endpoint: Handle client connection and subscription
     */
    @MessageMapping("/notifications/subscribe")
    public void handleSubscribe(@Payload String userId) {
        log.info("User subscribed to notifications: {}", userId);
    }

    /**
     * WebSocket endpoint: Receive and broadcast inventory alerts
     */
    @MessageMapping("/notifications/inventory-alert")
    @SendTo("/topic/inventory-alerts")
    public WebSocketMessage handleInventoryAlert(@Payload WebSocketMessage message) {
        log.info("Received inventory alert via WebSocket: {}", message.getDrugId());
        message.setTimestamp(java.time.LocalDateTime.now());
        return message;
    }

    /**
     * WebSocket endpoint: Receive and broadcast order updates
     */
    @MessageMapping("/notifications/order-update")
    @SendTo("/topic/order-updates")
    public WebSocketMessage handleOrderUpdate(@Payload WebSocketMessage message) {
        log.info("Received order update via WebSocket: {}", message.getOrderId());
        message.setTimestamp(java.time.LocalDateTime.now());
        return message;
    }

    /**
     * WebSocket endpoint: Receive and broadcast admin notifications
     */
    @MessageMapping("/notifications/admin")
    @SendTo("/topic/admin-notifications")
    public WebSocketMessage handleAdminNotification(@Payload WebSocketMessage message) {
        log.info("Received admin notification via WebSocket");
        message.setTimestamp(java.time.LocalDateTime.now());
        return message;
    }

    /**
     * Extract user ID from authentication principal
     * Note: This is a simplified implementation, adjust based on your security setup
     */
    private Long extractUserIdFromAuth(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            try {
                // Assuming user name/email can be converted to ID
                // This should be adapted to your actual user management
                return 1L; // Placeholder - implement based on your User principal
            } catch (Exception e) {
                log.warn("Could not extract user ID from authentication", e);
                return null;
            }
        }
        return null;
    }
}
