package com.pharmacy.dto.request;

import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateInventoryRequest {
    @NotNull(message = "Pharmacy ID is required")
    private Long pharmacyId;

    @NotNull(message = "Drug ID is required")
    private Long drugId;

    @NotNull(message = "Quantity is required")
    @Min(0)
    private Integer quantity;

    @NotNull
    @Min(0)
    private Integer minThreshold;

    @NotNull
    @Min(0)
    private Integer maxThreshold;
}
