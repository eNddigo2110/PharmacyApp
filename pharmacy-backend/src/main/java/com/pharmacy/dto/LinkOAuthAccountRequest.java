package com.pharmacy.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for linking Google OAuth account to an existing pharmacy user account.
 * User must authenticate with existing credentials before linking.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LinkOAuthAccountRequest {

    /**
     * Authorization code from Google OAuth2 flow.
     */
    @NotBlank(message = "Authorization code is required")
    private String code;

    /**
     * User's email address for existing pharmacy account.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    /**
     * User's password for existing pharmacy account.
     * Used to verify account ownership before linking.
     */
    @NotBlank(message = "Password is required")
    private String password;

    /**
     * Optional code verifier for PKCE flow.
     */
    private String codeVerifier;
}
