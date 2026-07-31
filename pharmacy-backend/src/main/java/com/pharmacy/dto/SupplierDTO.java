package com.pharmacy.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierDTO {
    private Long id;
    private String name;
    private String contactEmail;
    private String phone;
    private String apiEndpoint;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
