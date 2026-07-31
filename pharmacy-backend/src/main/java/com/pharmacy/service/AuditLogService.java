package com.pharmacy.service;

import com.pharmacy.dto.AuditLogDTO;
import com.pharmacy.entity.AuditLog;
import com.pharmacy.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public AuditLogDTO logAction(Long userId, String action, String entityType, Long entityId, String details, String ipAddress) {
        log.debug("Logging audit: action={}, entity={}, id={}", action, entityType, entityId);

        AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .timestamp(LocalDateTime.now())
                .build();

        AuditLog saved = auditLogRepository.save(auditLog);
        return toAuditLogDTO(saved);
    }

    public List<AuditLogDTO> getUserActivityLogs(Long userId) {
        return auditLogRepository.findByUserId(userId).stream()
                .map(this::toAuditLogDTO)
                .collect(Collectors.toList());
    }

    public List<AuditLogDTO> getEntityActivityLogs(String entityType) {
        return auditLogRepository.findByEntityType(entityType).stream()
                .map(this::toAuditLogDTO)
                .collect(Collectors.toList());
    }

    public List<AuditLogDTO> getActivityLogsSince(Long userId, LocalDateTime since) {
        return auditLogRepository.findUserActivitySince(userId, since).stream()
                .map(this::toAuditLogDTO)
                .collect(Collectors.toList());
    }

    private AuditLogDTO toAuditLogDTO(AuditLog log) {
        return AuditLogDTO.builder()
                .id(log.getId())
                .userId(log.getUserId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .details(log.getDetails())
                .ipAddress(log.getIpAddress())
                .timestamp(log.getTimestamp())
                .build();
    }
}
