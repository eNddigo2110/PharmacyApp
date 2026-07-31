package com.pharmacy.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.*;
import java.time.LocalDateTime;

/**
 * DTO for SupplierOrder entity
 * Used for API responses and data transfer
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierOrderDTO {
    private Long id;
    private Long supplierId;
    private String supplierName;
    private Long pharmacyId;
    private String pharmacyName;
    private Long drugId;
    private String drugName;
    private Integer quantity;
    @JsonSerialize(using = ToStringSerializer.class)
    private Double unitPrice;
    @JsonSerialize(using = ToStringSerializer.class)
    private Double totalPrice;
    private LocalDateTime orderDate;
    private LocalDateTime expectedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    private String status;
    private String orderType;
    private String notes;
    private String trackingNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
