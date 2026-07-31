package com.pharmacy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for exchanging Google authorization code for a pharmacy JWT token.
 * The frontend sends the auth code received from Google OAuth2 flow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoogleTokenRequest {

    /**
     * Authorization code from Google OAuth2 consent screen.
     * Received as 'code' URL parameter after user grants permission.
     */
    @NotBlank(message = "Authorization code is required")
    private String code;

    /**
     * Optional PKCE code verifier for additional security.
     * Used when implementing PKCE flow.
     */
    private String codeVerifier;

    /**
     * Optional redirect URI if different from configured default.
     * Must match the registered redirect URI in Google Console.
     */
    private String redirectUri;
}
