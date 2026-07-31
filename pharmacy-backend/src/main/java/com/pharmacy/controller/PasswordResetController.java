package com.pharmacy.controller;

import com.pharmacy.dto.PasswordResetRequest;
import com.pharmacy.dto.PasswordResetResponse;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/v1/password-reset")
@RequiredArgsConstructor
@Validated
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    /**
     * Request a password reset token
     * POST /api/v1/password-reset/request-token?email=user@example.com
     */
    @PostMapping("/request-token")
    public ResponseEntity<ApiResponse<PasswordResetResponse>> requestResetToken(
            @RequestParam
            @Email(message = "Email should be valid")
            @NotBlank(message = "Email is required")
            String email) {
        log.info("Password reset token requested for email");

        try {
            PasswordResetResponse response = passwordResetService.generateResetToken(email);
            return ResponseEntity.ok(ApiResponse.ok(response, response.getMessage()));
        } catch (Exception e) {
            log.error("Error generating password reset token", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while processing your request"));
        }
    }

    /**
     * Validate a reset token without resetting
     * POST /api/v1/password-reset/validate-token
     * Body: { "token": "..." }
     */
    @PostMapping("/validate-token")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateToken(
            @RequestBody Map<String, String> request) {
        log.info("Validating password reset token");

        String token = request.get("token");
        if (token == null || token.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Token is required"));
        }

        try {
            String email = passwordResetService.getUserEmailFromToken(token);

            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired reset token"));
            }

            Map<String, Object> data = new HashMap<>();
            data.put("valid", true);
            data.put("email", email);

            return ResponseEntity.ok(ApiResponse.ok(data, "Token is valid"));
        } catch (Exception e) {
            log.error("Error validating password reset token", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while validating the token"));
        }
    }

    /**
     * Reset password with token
     * POST /api/v1/password-reset/reset
     * Body: { "token": "...", "newPassword": "...", "passwordConfirm": "..." }
     */
    @PostMapping("/reset")
    public ResponseEntity<ApiResponse<PasswordResetResponse>> resetPassword(
            @Valid @RequestBody PasswordResetRequest request) {
        log.info("Processing password reset request");

        try {
            PasswordResetResponse response = passwordResetService.resetPassword(request);

            if (response.getSuccess()) {
                return ResponseEntity.ok(ApiResponse.ok(response, response.getMessage()));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(response.getMessage()));
            }
        } catch (Exception e) {
            log.error("Error resetting password", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while resetting your password"));
        }
    }

    /**
     * Check if a token is valid
     * GET /api/v1/password-reset/token/{token}/valid
     */
    @GetMapping("/token/{token}/valid")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkTokenValidity(
            @PathVariable String token) {
        log.info("Checking password reset token validity");

        try {
            String email = passwordResetService.getUserEmailFromToken(token);

            Map<String, Object> data = new HashMap<>();
            data.put("valid", email != null);

            if (email != null) {
                // Mask email for security
                String maskedEmail = maskEmail(email);
                data.put("email", maskedEmail);
                return ResponseEntity.ok(ApiResponse.ok(data, "Token is valid"));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired reset token"));
            }
        } catch (Exception e) {
            log.error("Error checking token validity", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while checking the token"));
        }
    }

    /**
     * Mask email for security (e.g., user@example.com -> u***@example.com)
     */
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }

        String[] parts = email.split("@");
        String prefix = parts[0];
        String domain = parts[1];

        if (prefix.length() <= 2) {
            return prefix.charAt(0) + "***@" + domain;
        }

        return prefix.charAt(0) + "***" + prefix.charAt(prefix.length() - 1) + "@" + domain;
    }
}
