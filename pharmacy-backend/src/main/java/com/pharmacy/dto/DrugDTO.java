package com.pharmacy.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrugDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Long categoryId;
    private String categoryName;
    private Long supplierId;
    private String supplierName;
    private LocalDate expiryDate;
    private String dosage;
    private String manufacturer;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
