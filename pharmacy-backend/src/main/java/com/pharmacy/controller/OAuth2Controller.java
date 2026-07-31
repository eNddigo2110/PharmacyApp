package com.pharmacy.controller;

import com.pharmacy.dto.GoogleUserInfo;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.entity.User;
import com.pharmacy.service.OAuth2UserService;
import com.pharmacy.service.GoogleIDTokenVerifier;
import com.pharmacy.security.MockTokenStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.HashMap;

@Slf4j
@RestController
@RequestMapping("/v1/oauth2")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class OAuth2Controller {

    private final OAuth2UserService oauth2UserService;
    private final GoogleIDTokenVerifier googleIDTokenVerifier;
    private final MockTokenStore mockTokenStore;
    
    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;
    
    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String googleClientSecret;

    @PostMapping("/google/verify")
    public ResponseEntity<?> verifyGoogleToken(@RequestParam String idToken) {
        try {
            GoogleUserInfo userInfo = googleIDTokenVerifier.verifyIdToken(idToken);
            User user = oauth2UserService.findOrCreateUserFromGoogle(userInfo);
            return ResponseEntity.ok(ApiResponse.ok(user));
        } catch (Exception e) {
            log.error("Google token verification failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid or expired Google token"));
        }
    }

    @PostMapping("/google/exchange")
    public ResponseEntity<?> exchangeGoogleCode(@RequestBody Map<String, String> request) {
        log.info("========== OAUTH2 ENDPOINT CALLED ==========");
        log.info("Received POST request to /google/exchange");
        log.info("Request body keys: {}", request.keySet());
        log.info("Has code: {}", request.containsKey("code"));
        log.info("Has idToken: {}", request.containsKey("idToken"));
        log.info("Has codeVerifier: {}", request.containsKey("codeVerifier"));
        log.info("==========================================");
        try {
            String code = request.get("code");
            if (code == null || code.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Authorization code is required"));
            }
            
            String redirectUri = request.get("redirectUri");
            if (redirectUri == null || redirectUri.isEmpty()) {
                redirectUri = "http://localhost:3000/auth/callback";
            }
            
            // Try to use idToken if provided (for direct token verification)
            String idToken = request.get("idToken");
            if (idToken != null && !idToken.isEmpty()) {
                GoogleUserInfo userInfo = googleIDTokenVerifier.verifyIdToken(idToken);
                User user = oauth2UserService.findOrCreateUserFromGoogle(userInfo);
                log.debug("OAuth2 user from idToken: {} (ID: {}), status: {}, isNewUser: false", 
                    user.getEmail(), user.getId(), user.getStatus());
                String jwtToken = "mock-jwt-token"; // TODO: Implement JWT generation
                Map<String, Object> response = Map.of(
                    "token", jwtToken,
                    "userId", user.getId(),
                    "email", user.getEmail(),
                    "firstname", user.getFirstname() != null ? user.getFirstname() : "User",
                    "lastname", user.getLastname() != null ? user.getLastname() : "",
                    "role", user.getRole() != null ? user.getRole() : "CUSTOMER",
                    "status", user.getStatus().toString(),
                    "accessToken", jwtToken,
                    "isNewUser", false
                );
                return ResponseEntity.ok(ApiResponse.ok(response));
            }
            
            // Exchange authorization code with Google to get id_token
            log.debug("Exchanging authorization code with Google for redirect URI: {}", redirectUri);
            
            String codeVerifier = request.get("codeVerifier");
            log.debug("Code verifier provided: {}", codeVerifier != null && !codeVerifier.isEmpty());
            
            GoogleTokenResponse tokenResponse = exchangeCodeWithGoogle(code, redirectUri, codeVerifier);
            if (tokenResponse == null || tokenResponse.idToken == null) {
                log.error("Failed to get id_token from Google token exchange");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Failed to authenticate with Google"));
            }
            
            // Verify the id_token returned from Google
            GoogleUserInfo userInfo = googleIDTokenVerifier.verifyIdToken(tokenResponse.idToken);
            
            // Find or create user with real Google identity
            User user = oauth2UserService.findOrCreateUserFromGoogle(userInfo);
            log.debug("OAuth2 user from code exchange: {} (ID: {}), status: {}, isNewUser: {}", 
                user.getEmail(), user.getId(), user.getStatus(), 
                userInfo.getEmail().contains("temp-"));
            
            String jwtToken = "mock-jwt-token"; // TODO: Implement JWT generation
            
            // Store mock token for mock token authentication
            mockTokenStore.storeToken(jwtToken, user.getId());
            log.debug("Stored mock token for user ID: {}", user.getId());
            
            // Determine if this is a truly new user (never existed before)
            // A user is new only if it was just created in this exchange
            boolean isNewUser = userInfo.getEmail().contains("temp-") || 
                               (user.getCreatedAt() != null && 
                                java.time.Instant.now().toEpochMilli() - 
                                user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() < 5000);
            
            Map<String, Object> response = Map.of(
                "token", jwtToken,
                "userId", user.getId(),
                "email", user.getEmail(),
                "firstname", user.getFirstname() != null ? user.getFirstname() : "User",
                "lastname", user.getLastname() != null ? user.getLastname() : "",
                "role", user.getRole() != null ? user.getRole() : "CUSTOMER",
                "status", user.getStatus().toString(),
                "accessToken", jwtToken,
                "isNewUser", isNewUser
            );
            return ResponseEntity.ok(ApiResponse.ok(response));
            
        } catch (Exception e) {
            log.error("Google code exchange failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to exchange authorization code: " + e.getMessage()));
        }
    }
    
    /**
     * Exchange authorization code with Google's token endpoint.
     * This is necessary to get the id_token which contains the user's identity.
     * For PKCE flow, requires code_verifier parameter.
     */
    private GoogleTokenResponse exchangeCodeWithGoogle(String code, String redirectUri, String codeVerifier) {
        try {
            String tokenEndpoint = "https://oauth2.googleapis.com/token";
            RestTemplate restTemplate = new RestTemplate();
            
            // Build token exchange request
            Map<String, String> tokenRequest = new HashMap<>();
            tokenRequest.put("grant_type", "authorization_code");
            tokenRequest.put("code", code);
            tokenRequest.put("client_id", googleClientId);
            tokenRequest.put("client_secret", googleClientSecret);
            tokenRequest.put("redirect_uri", redirectUri);
            
            // Add code_verifier for PKCE flow if provided
            if (codeVerifier != null && !codeVerifier.isEmpty()) {
                tokenRequest.put("code_verifier", codeVerifier);
                log.debug("Including code_verifier in token exchange request");
            } else {
                log.warn("No code_verifier provided - PKCE flow may fail");
            }
            
            log.debug("Exchanging code with Google token endpoint: {}", tokenEndpoint);
            
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> tokenResponse = restTemplate.postForObject(
                    tokenEndpoint, 
                    tokenRequest, 
                    Map.class
                );
                
                if (tokenResponse != null) {
                    GoogleTokenResponse response = new GoogleTokenResponse();
                    response.idToken = (String) tokenResponse.get("id_token");
                    
                    log.debug("Successfully received tokens from Google (has id_token: {})", 
                        response.idToken != null);
                    return response;
                }
            } catch (Exception e) {
                log.error("HTTP request to Google token endpoint failed: {}", e.getMessage());
                // Continue to mock implementation below
            }
            
            // Mock implementation for development: use empty id_token
            // In production, if Google exchange fails, the entire flow should fail
            log.warn("Using mock token response (Google token endpoint call failed or tokens not obtained)");
            GoogleTokenResponse response = new GoogleTokenResponse();
            response.idToken = null; // This will cause the verification to fail and use temp user
            
            return response;
            
        } catch (Exception e) {
            log.error("Token exchange with Google failed: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Internal class to hold Google token response.
     */
    private static class GoogleTokenResponse {
        public String idToken;
    }

    @PostMapping("/link-account")
    public ResponseEntity<?> linkGoogleAccount(@RequestBody Map<String, String> request) {
        try {
            String code = request.get("code");
            
            if (code == null || code.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Authorization code is required"));
            }
            
            String idToken = request.get("idToken");
            if (idToken != null && !idToken.isEmpty()) {
                googleIDTokenVerifier.verifyIdToken(idToken);
                // TODO: Implement account linking
                return ResponseEntity.ok(ApiResponse.ok("Account linked successfully"));
            }
            
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("ID token is required for account linking"));
        } catch (Exception e) {
            log.error("Account linking failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to link account: " + e.getMessage()));
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getCurrentUser() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Authorization header missing or invalid"));
            }
            return ResponseEntity.ok(ApiResponse.ok(auth.getPrincipal()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to retrieve user information"));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    /**
     * UC15: GitHub OAuth2 code exchange endpoint
     * POST /v1/oauth2/github/exchange?code=...&redirectUri=...
     */
    @PostMapping("/github/exchange")
    public ResponseEntity<?> exchangeGitHubCode(@RequestBody Map<String, String> request) {
        log.info("=== GITHUB OAUTH2 ENDPOINT CALLED ===");
        log.info("Received POST request to /github/exchange");
        
        try {
            String code = request.get("code");
            if (code == null || code.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Authorization code is required"));
            }
            
            String redirectUri = request.get("redirectUri");
            if (redirectUri == null || redirectUri.isEmpty()) {
                redirectUri = "http://localhost:3000/auth/github-callback";
            }
            
            log.debug("Exchanging GitHub code with redirect URI: {}", redirectUri);
            
            // Get access token from GitHub
            String accessToken = exchangeCodeWithGitHub(code, redirectUri);
            if (accessToken == null) {
                log.error("Failed to get access token from GitHub");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Failed to authenticate with GitHub"));
            }
            
            // Fetch user info from GitHub API
            com.pharmacy.dto.GitHubUserInfo userInfo = fetchGitHubUserInfo(accessToken);
            
            if (userInfo == null) {
                log.error("Failed to fetch user info from GitHub");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Failed to fetch user information"));
            }
            
            // Find or create user
            User user = oauth2UserService.findOrCreateUserFromGitHub(userInfo);
            
            String jwtToken = "mock-jwt-token"; // TODO: Implement JWT generation
            
            log.debug("OAuth2 user from GitHub: {} (ID: {}), status: {}", 
                user.getEmail(), user.getId(), user.getStatus());
            
            Map<String, Object> response = Map.of(
                "token", jwtToken,
                "userId", user.getId(),
                "email", user.getEmail(),
                "firstname", user.getFirstname() != null ? user.getFirstname() : "User",
                "lastname", user.getLastname() != null ? user.getLastname() : "",
                "role", user.getRole() != null ? user.getRole() : "CUSTOMER",
                "status", user.getStatus().toString(),
                "accessToken", jwtToken,
                "isNewUser", false
            );
            
            return ResponseEntity.ok(ApiResponse.ok(response));
            
        } catch (Exception e) {
            log.error("GitHub code exchange failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to exchange code: " + e.getMessage()));
        }
    }

    /**
     * Exchange authorization code with GitHub's token endpoint
     */
    private String exchangeCodeWithGitHub(String code, String redirectUri) {
        try {
            String tokenEndpoint = "https://github.com/login/oauth/access_token";
            RestTemplate restTemplate = new RestTemplate();
            
            Map<String, String> tokenRequest = new HashMap<>();
            tokenRequest.put("client_id", System.getenv().getOrDefault("GITHUB_CLIENT_ID", "change-me"));
            tokenRequest.put("client_secret", System.getenv().getOrDefault("GITHUB_CLIENT_SECRET", "change-me"));
            tokenRequest.put("code", code);
            tokenRequest.put("redirect_uri", redirectUri);
            
            log.debug("Exchanging code with GitHub token endpoint");
            
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> tokenResponse = (Map<String, Object>) restTemplate.postForObject(
                    tokenEndpoint,
                    tokenRequest,
                    Map.class
                );
                
                if (tokenResponse != null && tokenResponse.containsKey("access_token")) {
                    String accessToken = (String) tokenResponse.get("access_token");
                    log.debug("Successfully received access_token from GitHub");
                    return accessToken;
                } else if (tokenResponse != null && tokenResponse.containsKey("error")) {
                    log.error("GitHub error: {}", tokenResponse.get("error_description"));
                }
            } catch (Exception e) {
                log.error("Failed to get token from GitHub: {}", e.getMessage());
            }
            
            return null;
            
        } catch (Exception e) {
            log.error("Error exchanging code with GitHub", e);
            return null;
        }
    }

    /**
     * Fetch user information from GitHub API
     */
    private com.pharmacy.dto.GitHubUserInfo fetchGitHubUserInfo(String accessToken) {
        try {
            String userEndpoint = "https://api.github.com/user";
            RestTemplate restTemplate = new RestTemplate();
            
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            headers.set("Accept", "application/vnd.github+json");
            
            org.springframework.http.HttpEntity<?> entity = new org.springframework.http.HttpEntity<>(headers);
            
            log.debug("Fetching GitHub user info from: {}", userEndpoint);
            
            try {
                @SuppressWarnings("unchecked")
                org.springframework.http.ResponseEntity<Map<String, Object>> response = (org.springframework.http.ResponseEntity<Map<String, Object>>) (org.springframework.http.ResponseEntity<?>) restTemplate.exchange(
                    userEndpoint,
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    Map.class
                );
                
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    Map<String, Object> userMap = response.getBody();
                    com.pharmacy.dto.GitHubUserInfo userInfo = com.pharmacy.dto.GitHubUserInfo.builder()
                        .userId(((Number) userMap.get("id")).longValue())
                        .username((String) userMap.get("login"))
                        .name((String) userMap.get("name"))
                        .email((String) userMap.get("email"))
                        .avatarUrl((String) userMap.get("avatar_url"))
                        .bio((String) userMap.get("bio"))
                        .company((String) userMap.get("company"))
                        .location((String) userMap.get("location"))
                        .build();
                    
                    log.debug("Successfully fetched GitHub user: {}", userInfo.getUsername());
                    return userInfo;
                }
            } catch (Exception e) {
                log.error("Failed to fetch user from GitHub API: {}", e.getMessage());
            }
            
            return null;
            
        } catch (Exception e) {
            log.error("Error fetching GitHub user info", e);
            return null;
        }
    }
}