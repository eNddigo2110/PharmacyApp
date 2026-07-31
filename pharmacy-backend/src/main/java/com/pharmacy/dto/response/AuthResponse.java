package com.pharmacy.dto.response;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private Long userId;
    private String email;
    private String firstname;
    private String lastname;
    private String role;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}
