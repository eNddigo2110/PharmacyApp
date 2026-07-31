package com.pharmacy.controller;

import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.dto.response.UserApprovalResponse;
import com.pharmacy.entity.User;
import com.pharmacy.entity.UserStatus;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserRepository userRepository;

    /**
     * Get all pending user registrations
     */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<UserApprovalResponse>>> getPendingUsers() {
        List<User> pendingUsers = userRepository.findByStatus(UserStatus.PENDING);
        
        List<UserApprovalResponse> responses = pendingUsers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.ok(responses, "Pending users retrieved"));
    }

    /**
     * Get all users with their status
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserApprovalResponse>>> getAllUsers() {
        List<User> allUsers = userRepository.findAll();
        
        List<UserApprovalResponse> responses = allUsers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.ok(responses, "All users retrieved"));
    }

    /**
     * Approve a pending user registration
     */
    @PostMapping("/{userId}/approve")
    public ResponseEntity<ApiResponse<UserApprovalResponse>> approveUser(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getStatus() != UserStatus.PENDING) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("User is not in pending status"));
        }

        user.setStatus(UserStatus.APPROVED);
        user.setApprovedAt(LocalDateTime.now());
        User approvedUser = userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.ok(
                mapToResponse(approvedUser), 
                "User approved successfully"
        ));
    }

    /**
     * Reject a pending user registration
     */
    @PostMapping("/{userId}/reject")
    public ResponseEntity<ApiResponse<UserApprovalResponse>> rejectUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String reason) {
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getStatus() != UserStatus.PENDING) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("User is not in pending status"));
        }

        user.setStatus(UserStatus.REJECTED);
        User rejectedUser = userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.ok(
                mapToResponse(rejectedUser),
                "User rejected successfully"
        ));
    }

    /**
     * Get user approval status
     */
    @GetMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<UserApprovalResponse>> getUserStatus(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return ResponseEntity.ok(ApiResponse.ok(
                mapToResponse(user),
                "User status retrieved"
        ));
    }

    private UserApprovalResponse mapToResponse(User user) {
        return UserApprovalResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .approvedAt(user.getApprovedAt())
                .build();
    }
}
