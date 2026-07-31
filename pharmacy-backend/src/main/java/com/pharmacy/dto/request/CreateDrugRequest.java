package com.pharmacy.dto.request;

import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateDrugRequest {
    @NotBlank(message = "Drug name is required")
    @Size(min = 2, max = 255)
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin("0.01")
    private java.math.BigDecimal price;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotNull(message = "Supplier ID is required")
    private Long supplierId;

    @NotNull(message = "Expiry date is required")
    private java.time.LocalDate expiryDate;

    @Size(max = 100)
    private String dosage;

    @Size(max = 255)
    private String manufacturer;
}
