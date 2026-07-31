package com.pharmacy.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Detailed inventory status including alerts and demand info
 * Used for admin dashboard to track stock levels and customer demand
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryStatusDTO {
    
    private Long inventoryId;
    private Long drugId;
    private String drugName;
    private Long pharmacyId;
    private String pharmacyName;
    private String pharmacyCity;
    
    // Current status
    private Integer currentQuantity;
    private Integer minThreshold;
    private Integer maxThreshold;
    
    // Alert flags
    private Boolean isLowStock;      // quantity < minThreshold
    private Boolean isOutOfStock;    // quantity <= 0
    private Boolean isOverstock;     // quantity >= maxThreshold
    
    // Demand info
    private Integer recentOrderCount;  // Orders in last 7 days
    private Integer pendingOrders;     // Outstanding backorders
    private String stockStatus;        // "CRITICAL", "LOW", "NORMAL", "HIGH"
    
    // Recommendation
    private String recommendation;     // e.g., "Urgently reorder 100 units"
    
    private LocalDateTime lastUpdated;
    private LocalDateTime createdAt;
}
