package com.pharmacy.dto;

import lombok.*;
import java.time.LocalDateTime;

/**
 * DTO for ReorderPoint entity
 * Used for API responses and configuration updates
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReorderPointDTO {
    private Long id;
    private Long pharmacyId;
    private String pharmacyName;
    private Long drugId;
    private String drugName;
    private Long supplierId;
    private String supplierName;
    private Integer reorderQuantity;
    private Integer preferredOrderQuantity;
    private Integer leadTimeDays;
    private Boolean isActive;
    private LocalDateTime lastAutoOrderDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
