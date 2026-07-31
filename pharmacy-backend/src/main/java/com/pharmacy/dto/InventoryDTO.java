package com.pharmacy.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryDTO {
    private Long id;
    
    // Pharmacy info
    private Long pharmacyId;
    private String pharmacyName;
    private String pharmacyCity;
    private String pharmacyAddress;
    private String pharmacyPhone;
    
    // Drug info
    private Long drugId;
    private String drugName;
    private String drugDescription;
    @JsonSerialize(using = ToStringSerializer.class)
    private Double drugPrice;
    
    // Inventory info
    private Integer quantity;
    private Integer minThreshold;
    private Integer maxThreshold;
    private Boolean isLowStock;
    private LocalDateTime lastUpdated;
    private LocalDateTime createdAt;
}
