package com.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for OAuth2 authentication responses.
 * Returned after successful OAuth2 authentication or account linking.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OAuth2AuthResponse {

    /**
     * JWT access token for subsequent API requests.
     */
    private String accessToken;

    /**
     * Refresh token for obtaining new access tokens.
     */
    private String refreshToken;

    /**
     * Access token expiration time in seconds.
     */
    private Long expiresIn;

    /**
     * Token type (typically "Bearer").
     */
    private String tokenType;

    /**
     * Authenticated user ID.
     */
    private Long userId;

    /**
     * Authenticated user's email.
     */
    private String email;

    /**
     * Authenticated user's first name.
     */
    private String firstname;

    /**
     * Authenticated user's last name.
     */
    private String lastname;

    /**
     * User's role in pharmacy system.
     */
    private String role;

    /**
     * User's account status.
     */
    private String status;

    /**
     * Whether this is from OAuth or traditional auth (for tracking purposes).
     */
    private Boolean isOAuthLogin;

    /**
     * Whether this is the first time user is logging in via OAuth.
     */
    private Boolean isNewUser;
}
