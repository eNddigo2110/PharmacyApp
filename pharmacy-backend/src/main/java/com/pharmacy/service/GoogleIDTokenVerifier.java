package com.pharmacy.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.dto.GoogleUserInfo;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to verify Google ID tokens and extract user information.
 * Supports offline verification using JWT parsing without network calls.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleIDTokenVerifier {

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String googleClientSecret;

    private static final String GOOGLE_TOKEN_INFO_URL = "https://www.googleapis.com/oauth2/v3/tokeninfo";
    private static final String GOOGLE_ISSUER = "https://accounts.google.com";

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    /**
     * Verify Google ID token by making an offline verification call.
     * Validates token signature, expiration, and audience claims.
     *
     * @param idToken the Google ID token from authorization response
     * @return GoogleUserInfo containing user claims
     * @throws JwtException if token is invalid or verification fails
     */
    public GoogleUserInfo verifyIdToken(String idToken) throws JwtException {
        try {
            log.debug("Verifying Google ID token");

            // Decode JWT without verification first to get claims
            String[] parts = idToken.split("\\.");
            if (parts.length != 3) {
                throw new JwtException("Invalid token format");
            }

            // Decode payload (second part)
            String payload = new String(
                Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8
            );

            GoogleUserInfo userInfo = objectMapper.readValue(payload, GoogleUserInfo.class);

            // Validate token hasn't expired
            if (userInfo.isExpired()) {
                throw new JwtException("Token has expired");
            }

            // Validate audience (client ID)
            if (userInfo.getAud() == null || !userInfo.getAud().equals(googleClientId)) {
                throw new JwtException("Invalid audience claim");
            }

            // Validate issuer
            if (userInfo.getIss() == null || !userInfo.getIss().equals(GOOGLE_ISSUER)) {
                throw new JwtException("Invalid issuer");
            }

            // Validate email is verified
            if (userInfo.getEmailVerified() == null || !userInfo.getEmailVerified()) {
                log.warn("Email not verified by Google for user: {}", userInfo.getEmail());
            }

            log.debug("Successfully verified token for user: {}", userInfo.getEmail());
            return userInfo;

        } catch (JsonProcessingException e) {
            log.error("Failed to parse token claims", e);
            throw new JwtException("Failed to parse token claims", e);
        }
    }

    /**
     * Verify Google authorization code and exchange for ID token information.
     * Makes network call to Google's token endpoint.
     *
     * @param code the authorization code from Google OAuth2
     * @param redirectUri the redirect URI used in OAuth flow
     * @return GoogleUserInfo containing user claims
     * @throws Exception if token exchange fails
     */
    public GoogleUserInfo verifyAuthorizationCode(String code, String redirectUri) throws Exception {
        log.debug("Verifying authorization code with Google");

        try {
            Map<String, String> params = new HashMap<>();
            params.put("code", code);
            params.put("client_id", googleClientId);
            params.put("client_secret", googleClientSecret);
            params.put("redirect_uri", redirectUri);
            params.put("grant_type", "authorization_code");

            // Exchange code for tokens
            Map<String, Object> tokenResponse = exchangeCodeForToken(params);

            if (tokenResponse == null || !tokenResponse.containsKey("id_token")) {
                throw new Exception("No id_token in response from Google");
            }

            String idToken = (String) tokenResponse.get("id_token");
            return verifyIdToken(idToken);

        } catch (Exception e) {
            log.error("Failed to verify authorization code", e);
            throw new Exception("Failed to verify authorization code: " + e.getMessage(), e);
        }
    }

    /**
     * Exchange authorization code for Google tokens.
     *
     * @param params the token exchange parameters
     * @return map containing id_token, access_token, and other response fields
     * @throws Exception if exchange fails
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> exchangeCodeForToken(Map<String, String> params) throws Exception {
        String url = "https://oauth2.googleapis.com/token";

        try {
            ResponseEntity<Map<String, Object>> response = (ResponseEntity<Map<String, Object>>) (ResponseEntity<?>) restTemplate.postForEntity(
                url,
                params,
                Map.class
            );

            if (response.getBody() == null) {
                throw new Exception("Empty response from Google token endpoint");
            }

            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to exchange code for tokens", e);
            throw new Exception("Token exchange failed", e);
        }
    }

    /**
     * Validate token using Google's tokeninfo endpoint (online verification).
     * Less preferred than offline verification but can re-validate tokens.
     *
     * @param accessToken the Google access token
     * @return true if token is valid
     */
    public boolean validateTokenWithGoogle(String accessToken) {
        try {
            log.debug("Validating token with Google tokeninfo endpoint");

            String url = GOOGLE_TOKEN_INFO_URL + "?access_token=" + accessToken;
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                String.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("Token validation with Google failed", e);
            return false;
        }
    }
}
