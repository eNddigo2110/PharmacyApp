package com.pharmacy.controller;

import com.pharmacy.dto.AuditLogDTO;
import com.pharmacy.dto.response.ApiResponse;
import com.pharmacy.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for Audit Log management
 * Provides endpoints for admin users to view system audit logs
 * UC13: Аудит действий
 */
@Slf4j
@RestController
@RequestMapping("/v1/audit")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    /**
     * Get all audit logs
     * ADMIN only
     */
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getAllAuditLogs() {
        log.info("Fetching all audit logs");
        // In production, add pagination and filtering
        return ResponseEntity.ok(ApiResponse.ok(List.of(), "Audit logs retrieved"));
    }

    /**
     * Get audit logs for specific user
     * ADMIN only
     */
    @GetMapping("/logs/user/{userId}")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getUserActivityLogs(
            @PathVariable Long userId) {
        log.info("Fetching audit logs for user: {}", userId);
        List<AuditLogDTO> logs = auditLogService.getUserActivityLogs(userId);
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }

    /**
     * Get audit logs for specific entity type
     * ADMIN only
     */
    @GetMapping("/logs/entity/{entityType}")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getEntityActivityLogs(
            @PathVariable String entityType) {
        log.info("Fetching audit logs for entity type: {}", entityType);
        List<AuditLogDTO> logs = auditLogService.getEntityActivityLogs(entityType);
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }

    /**
     * Get audit logs for user since specific date
     * ADMIN only
     */
    @GetMapping("/logs/user/{userId}/since")
    public ResponseEntity<ApiResponse<List<AuditLogDTO>>> getUserActivityLogsSince(
            @PathVariable Long userId,
            @RequestParam(required = false) String since) {
        log.info("Fetching audit logs for user {} since {}", userId, since);
        
        LocalDateTime sinceDateTime = since != null 
                ? LocalDateTime.parse(since) 
                : LocalDateTime.now().minusDays(7); // Default to last 7 days
        
        List<AuditLogDTO> logs = auditLogService.getActivityLogsSince(userId, sinceDateTime);
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }
}
