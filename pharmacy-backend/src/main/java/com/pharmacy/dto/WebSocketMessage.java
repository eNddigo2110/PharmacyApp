package com.pharmacy.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import java.time.LocalDateTime;

/**
 * WebSocket message DTO for real-time notifications.
 * Represents messages sent via WebSocket to clients for various events.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WebSocketMessage {

    /**
     * Type of notification message
     */
    @NonNull
    private MessageType messageType;

    /**
     * Severity level of the message
     */
    @NonNull
    private Severity severity;

    /**
     * The actual message content
     */
    @NonNull
    private String message;

    /**
     * ID of the related drug (if applicable)
     */
    private Long drugId;

    /**
     * ID of the related pharmacy
     */
    private Long pharmacyId;

    /**
     * ID of the related order (for ORDER_STATUS messages)
     */
    private Long orderId;

    /**
     * Timestamp when the message was created
     */
    private LocalDateTime timestamp;

    /**
     * Additional data payload
     */
    private Object data;

    /**
     * Source user ID (who triggered the event)
     */
    private Long sourceUserId;

    /**
     * Target user ID (if message is for a specific user)
     */
    private Long targetUserId;

    /**
     * Message type enumeration
     */
    public enum MessageType {
        INVENTORY_ALERT,
        ORDER_STATUS,
        ADMIN_NOTIFICATION,
        SYSTEM_ALERT,
        STOCK_WARNING,
        DELIVERY_UPDATE
    }

    /**
     * Severity level enumeration
     */
    public enum Severity {
        CRITICAL,
        HIGH,
        NORMAL,
        LOW,
        INFO
    }

    /**
     * Create an inventory alert message
     */
    public static WebSocketMessage inventoryAlert(Long drugId, Long pharmacyId, String message, Severity severity) {
        return WebSocketMessage.builder()
                .messageType(MessageType.INVENTORY_ALERT)
                .severity(severity)
                .drugId(drugId)
                .pharmacyId(pharmacyId)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create an order status message
     */
    public static WebSocketMessage orderStatus(Long orderId, String message, Severity severity) {
        return WebSocketMessage.builder()
                .messageType(MessageType.ORDER_STATUS)
                .severity(severity)
                .orderId(orderId)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create an admin notification message
     */
    public static WebSocketMessage adminNotification(String message, Severity severity) {
        return WebSocketMessage.builder()
                .messageType(MessageType.ADMIN_NOTIFICATION)
                .severity(severity)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
