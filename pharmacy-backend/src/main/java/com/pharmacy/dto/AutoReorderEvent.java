package com.pharmacy.dto;

import lombok.*;
import java.time.LocalDateTime;

/**
 * Event class for WebSocket notifications about auto-reorder events
 * Sent to admin users in real-time
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutoReorderEvent {
    private String eventType; // AUTO_ORDER_CREATED, AUTO_ORDER_FAILED, etc.
    private Long orderId;
    private Long pharmacyId;
    private String pharmacyName;
    private Long drugId;
    private String drugName;
    private Long supplierId;
    private String supplierName;
    private Integer quantity;
    private String message;
    private LocalDateTime timestamp;
    private String severity; // INFO, WARNING, ERROR

    // Helper method to create order creation event
    public static AutoReorderEvent orderCreated(Long orderId, Long pharmacyId, String pharmacyName,
                                               Long drugId, String drugName, Long supplierId,
                                               String supplierName, Integer quantity) {
        return builder()
                .eventType("AUTO_ORDER_CREATED")
                .orderId(orderId)
                .pharmacyId(pharmacyId)
                .pharmacyName(pharmacyName)
                .drugId(drugId)
                .drugName(drugName)
                .supplierId(supplierId)
                .supplierName(supplierName)
                .quantity(quantity)
                .message("Auto-reorder created for " + drugName + " at " + pharmacyName)
                .timestamp(LocalDateTime.now())
                .severity("INFO")
                .build();
    }

    // Helper method to create order failure event
    public static AutoReorderEvent orderFailed(Long pharmacyId, String pharmacyName,
                                              Long drugId, String drugName, String reason) {
        return builder()
                .eventType("AUTO_ORDER_FAILED")
                .pharmacyId(pharmacyId)
                .pharmacyName(pharmacyName)
                .drugId(drugId)
                .drugName(drugName)
                .message("Failed to create auto-reorder: " + reason)
                .timestamp(LocalDateTime.now())
                .severity("WARNING")
                .build();
    }
}
