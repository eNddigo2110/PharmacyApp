package com.pharmacy.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDTO {
    private Long id;
    private Long orderId;
    private Long drugId;
    private String drugName;
    private Integer quantity;
    @JsonSerialize(using = ToStringSerializer.class)
    private Double unitPrice;
    @JsonSerialize(using = ToStringSerializer.class)
    private Double totalPrice;
    private LocalDateTime createdAt;
}
