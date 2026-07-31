package com.pharmacy.dto.request;

import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePharmacyRequest {
    @NotBlank(message = "Pharmacy name is required")
    @Size(min = 2, max = 255)
    private String name;

    @NotBlank(message = "Address is required")
    @Size(min = 5, max = 500)
    private String address;

    @NotBlank(message = "City is required")
    @Size(min = 2, max = 100)
    private String city;

    @Size(max = 20)
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number")
    private String phone;

    @Email
    private String email;

    private Double latitude;
    private Double longitude;
}
