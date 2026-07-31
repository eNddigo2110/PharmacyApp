package com.pharmacy.controller;

import com.pharmacy.dto.request.LoginRequest;
import com.pharmacy.dto.request.RegisterRequest;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.dto.response.AuthResponse;
import com.pharmacy.entity.User;
import com.pharmacy.entity.UserRole;
import com.pharmacy.entity.UserStatus;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.UserRepository;
import com.pharmacy.security.JwtTokenProvider;
import com.pharmacy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Object>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            // Create user - new registrations start as PENDING
            userService.createUser(
                    request.getEmail(),
                    request.getFirstname(),
                    request.getLastname(),
                    request.getPassword(),
                    UserRole.CUSTOMER
            );

            // Get the created user
            User newUser = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found after creation"));

            // Return message that admin approval is needed
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok(
                        Map.of(
                            "userId", newUser.getId(),
                            "email", newUser.getEmail(),
                            "status", "PENDING",
                            "message", "Registration successful. Please wait for admin approval."
                        ),
                        "Registration successful. Admin approval required."
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

            if (!userService.verifyPassword(request.getPassword(), user.getPasswordHash())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid email or password"));
            }

            // Check if user is approved
            if (user.getStatus() == UserStatus.PENDING) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Your account is pending admin approval"));
            }

            if (user.getStatus() == UserStatus.REJECTED) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Your account has been rejected"));
            }

            // Generate tokens
            String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getEmail());

            AuthResponse response = AuthResponse.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .firstname(user.getFirstname())
                    .lastname(user.getLastname())
                    .role(user.getRole().name())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresIn(jwtTokenProvider.getExpirationMillis())
                    .build();

            return ResponseEntity.ok(ApiResponse.ok(response, "Login successful"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Login failed"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");

            if (!jwtTokenProvider.isTokenValid(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired token"));
            }

            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());

            AuthResponse response = AuthResponse.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .firstname(user.getFirstname())
                    .lastname(user.getLastname())
                    .role(user.getRole().name())
                    .accessToken(newAccessToken)
                    .expiresIn(jwtTokenProvider.getExpirationMillis())
                    .build();

            return ResponseEntity.ok(ApiResponse.ok(response, "Token refreshed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token refresh failed"));
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<Boolean>> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            boolean isValid = jwtTokenProvider.isTokenValid(token);
            return ResponseEntity.ok(ApiResponse.ok(isValid, "Token verification completed"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.ok(false, "Token is invalid"));
        }
    }
}
