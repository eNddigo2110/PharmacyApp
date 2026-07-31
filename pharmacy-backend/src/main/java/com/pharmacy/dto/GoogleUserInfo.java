package com.pharmacy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing user information extracted from Google ID token.
 * Maps Google claims to pharmacy user properties.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoogleUserInfo {

    /**
     * Google account unique identifier (sub claim from ID token).
     */
    @JsonProperty("sub")
    private String accountId;

    /**
     * User's email address (email claim).
     */
    private String email;

    /**
     * User's full name (name claim).
     */
    private String name;

    /**
     * User's family name (family_name claim).
     */
    @JsonProperty("family_name")
    private String familyName;

    /**
     * User's given name (given_name claim).
     */
    @JsonProperty("given_name")
    private String givenName;

    /**
     * URL to user's profile picture (picture claim).
     */
    private String picture;

    /**
     * Email verification status from Google (email_verified claim).
     */
    @JsonProperty("email_verified")
    private Boolean emailVerified;

    /**
     * ISO 639 locale (locale claim).
     */
    private String locale;

    /**
     * Issued at timestamp (iat claim).
     */
    private Long iat;

    /**
     * Expiration timestamp (exp claim).
     */
    private Long exp;

    /**
     * Token audience - should be the client ID (aud claim).
     */
    private String aud;

    /**
     * Token issuer (iss claim).
     */
    private String iss;

    /**
     * Extract first name from given_name or name field.
     * Fallback to name if given_name is not available.
     *
     * @return the first name
     */
    public String getFirstname() {
        if (givenName != null && !givenName.isEmpty()) {
            return givenName;
        }
        if (name != null) {
            String[] parts = name.split(" ");
            return parts[0];
        }
        return email.split("@")[0];
    }

    /**
     * Extract last name from family_name or name field.
     * Fallback to empty string if not available.
     *
     * @return the last name
     */
    public String getLastname() {
        if (familyName != null && !familyName.isEmpty()) {
            return familyName;
        }
        if (name != null) {
            String[] parts = name.split(" ");
            return parts.length > 1 ? parts[parts.length - 1] : "";
        }
        return "";
    }

    /**
     * Check if the token has expired.
     *
     * @return true if token has expired
     */
    public boolean isExpired() {
        if (exp == null) {
            return false;
        }
        return System.currentTimeMillis() / 1000 > exp;
    }
}
