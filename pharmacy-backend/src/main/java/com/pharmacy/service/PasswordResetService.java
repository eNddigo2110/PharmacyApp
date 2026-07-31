package com.pharmacy.service;

import com.pharmacy.dto.PasswordResetRequest;
import com.pharmacy.dto.PasswordResetResponse;
import com.pharmacy.entity.PasswordResetToken;
import com.pharmacy.entity.User;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.PasswordResetTokenRepository;
import com.pharmacy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PasswordResetService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.password-reset.expiry-minutes:15}")
    private int expiryMinutes;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    /**
     * Generate a reset token for the given email and send it via email
     */
    public PasswordResetResponse generateResetToken(String email) {
        log.info("Generating password reset token for email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Password reset requested for non-existent email: {}", email);
                    // Don't reveal if user exists for security
                    return new ResourceNotFoundException("If this email exists, a password reset link will be sent");
                });

        // Check if user has too many existing valid tokens (prevent spam)
        long validTokenCount = passwordResetTokenRepository.countValidTokensByUser(user);
        if (validTokenCount >= 5) {
            log.warn("User {} has too many valid reset tokens", user.getId());
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Too many reset requests. Please try again later.")
                    .build();
        }

        // Generate token (32-64 chars)
        String rawToken = generateSecureToken();
        String hashedToken = passwordEncoder.encode(rawToken);

        // Create and save token
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .token(hashedToken)
                .expiryDate(LocalDateTime.now().plusMinutes(expiryMinutes))
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);
        log.info("Password reset token created for user: {}", user.getId());

        // Build reset URL
        String resetUrl = String.format("%s/reset-password?token=%s", frontendUrl, rawToken);

        // Send email
        try {
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstname(), resetUrl, expiryMinutes);
            log.info("Password reset email sent to: {}", email);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", email, e);
            // Still return success as token was created, email failure shouldn't block the process
        }

        return PasswordResetResponse.builder()
                .success(true)
                .message("If email exists, a password reset link has been sent")
                .build();
    }

    /**
     * Validate a reset token without resetting the password
     */
    @Transactional(readOnly = true)
    public boolean validateResetToken(String token) {
        log.info("Validating password reset token");

        Optional<PasswordResetToken> resetToken = passwordResetTokenRepository.findByToken(token);

        if (resetToken.isEmpty()) {
            log.warn("Token not found in database");
            return false;
        }

        PasswordResetToken tokenEntity = resetToken.get();

        // Check if matches hash and is valid
        if (passwordEncoder.matches(token, tokenEntity.getToken())) {
            return tokenEntity.isValid();
        }

        log.warn("Token validation failed");
        return false;
    }

    /**
     * Extract user from valid token (for frontend to check token validity)
     */
    @Transactional(readOnly = true)
    public String getUserEmailFromToken(String token) {
        log.info("Extracting user from reset token");

        Optional<PasswordResetToken> resetToken = passwordResetTokenRepository.findByToken(token);

        if (resetToken.isEmpty()) {
            return null;
        }

        PasswordResetToken tokenEntity = resetToken.get();

        // Check if matches hash and is valid
        if (passwordEncoder.matches(token, tokenEntity.getToken()) && tokenEntity.isValid()) {
            return tokenEntity.getUser().getEmail();
        }

        return null;
    }

    /**
     * Reset password using valid token
     */
    public PasswordResetResponse resetPassword(PasswordResetRequest request) {
        log.info("Processing password reset request");

        // Validate request
        if (!request.getNewPassword().equals(request.getPasswordConfirm())) {
            log.warn("Password reset failed: passwords do not match");
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Passwords do not match")
                    .build();
        }

        if (!isPasswordValid(request.getNewPassword())) {
            log.warn("Password reset failed: password does not meet requirements");
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Password must be at least 8 characters and contain uppercase, lowercase, numbers, and symbols")
                    .build();
        }

        // Find token
        Optional<PasswordResetToken> resetTokenOpt = passwordResetTokenRepository.findByToken(request.getToken());

        if (resetTokenOpt.isEmpty()) {
            log.warn("Password reset failed: token not found");
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Invalid or expired reset token")
                    .build();
        }

        PasswordResetToken resetToken = resetTokenOpt.get();

        // Validate token
        if (!passwordEncoder.matches(request.getToken(), resetToken.getToken())) {
            log.warn("Password reset failed: token hash mismatch");
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Invalid reset token")
                    .build();
        }

        if (!resetToken.isValid()) {
            log.warn("Password reset failed: token expired or already used");
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("This reset token has expired or has already been used")
                    .build();
        }

        // Update user password
        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Mark token as used
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("Password successfully reset for user: {}", user.getId());

        return PasswordResetResponse.builder()
                .success(true)
                .message("Password has been successfully reset")
                .build();
    }

    /**
     * Clean up expired tokens (scheduled job)
     */
    public void cleanupExpiredTokens() {
        log.info("Starting cleanup of expired password reset tokens");
        try {
            passwordResetTokenRepository.deleteAllExpired();
            log.info("Expired password reset tokens cleaned up successfully");
        } catch (Exception e) {
            log.error("Error during password reset token cleanup", e);
        }
    }

    /**
     * Generate a secure random token (32-64 characters)
     */
    private String generateSecureToken() {
        SecureRandom random = new SecureRandom();
        byte[] tokenBytes = new byte[32];
        random.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    /**
     * Validate password strength
     * Requirements: min 8 chars, uppercase, lowercase, number, symbol
     */
    private boolean isPasswordValid(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasNumber = password.matches(".*\\d.*");
        boolean hasSymbol = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");

        return hasUppercase && hasLowercase && hasNumber && hasSymbol;
    }
}
