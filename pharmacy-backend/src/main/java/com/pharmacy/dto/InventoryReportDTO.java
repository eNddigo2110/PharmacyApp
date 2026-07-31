package com.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReportDTO {
    private Long totalItems;
    private Long lowStockCount;
    private Long overStockCount;
    private Long normalStockCount;
    private Double totalInventoryValue;
    private Integer totalQuantity;
    private Integer averageQuantity;
    private Long pharmaciesCount;
    private Long drugsCount;
    private Integer maxQuantity;
    private Integer minQuantity;
}
