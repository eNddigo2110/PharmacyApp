package com.pharmacy.dto.request;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemRequest {
        private Long drugId;
        private Integer quantity;
        private java.math.BigDecimal unitPrice;
    }
    
    private List<OrderItemRequest> items;
    private String notes;
}
