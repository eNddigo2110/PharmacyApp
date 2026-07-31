package com.pharmacy.controller;

import com.pharmacy.entity.User;
import com.pharmacy.entity.UserRole;
import com.pharmacy.entity.UserStatus;
import com.pharmacy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Admin Initialization Controller
 * Used only for initial setup - creates admin user with predefined credentials
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Initialize admin user - call this endpoint once to create admin account
     * Endpoint: POST http://localhost:8080/api/admin/init
     */
    @PostMapping("/init")
    public ResponseEntity<?> initializeAdmin() {
        // Check if admin already exists
        if (userRepository.findByEmail("admin@pharmacy.com").isPresent()) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "Admin already exists");
            response.put("email", "admin@pharmacy.com");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        try {
            // Create admin user
            User admin = new User();
            admin.setEmail("admin@pharmacy.com");
            admin.setFirstname("Admin");
            admin.setLastname("User");
            admin.setRole(UserRole.ADMIN);
            admin.setStatus(UserStatus.APPROVED);
            admin.setApprovedAt(LocalDateTime.now());
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));

            userRepository.save(admin);

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("email", admin.getEmail());
            response.put("firstname", admin.getFirstname());
            response.put("lastname", admin.getLastname());
            response.put("role", admin.getRole().toString());
            response.put("password", "Admin@123");
            response.put("message", "Admin user created successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get admin info
     */
    @GetMapping("/info")
    public ResponseEntity<?> getAdminInfo() {
        var admin = userRepository.findByEmail("admin@pharmacy.com");
        
        if (admin.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "Admin not found");
            response.put("message", "Call POST /api/admin/init to create admin user");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        User adminUser = admin.get();
        Map<String, String> response = new HashMap<>();
        response.put("email", adminUser.getEmail());
        response.put("firstname", adminUser.getFirstname());
        response.put("lastname", adminUser.getLastname());
        response.put("role", adminUser.getRole().toString());

        return ResponseEntity.ok(response);
    }
}
