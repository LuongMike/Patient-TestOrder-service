package com.team4.patientservice.controller;

import com.team4.patientservice.dto.AuditLogResponse;
import com.team4.patientservice.model.AuditLog;
import com.team4.patientservice.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for audit log operations in Patient Service.
 * Provides endpoints for retrieving audit logs with pagination and filtering.
 * Requires ADMIN or LAB_MANAGER role.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Audit Log", description = "Audit log endpoints for Patient Service")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    /**
     * Retrieves audit logs with pagination, sorting and filtering.
     * Supports filtering by user ID, action type, entity name, and date range.
     *
     * @param page page number (0-based)
     * @param size page size
     * @param sort sort field and direction (e.g., "timestamp,desc")
     * @param userId optional filter by user ID (actorId)
     * @param action optional filter by action type
     * @param entityName optional filter by entity name (PATIENT, TEST_ORDER, etc.)
     * @param fromDate optional filter by start date (ISO format: yyyy-MM-dd'T'HH:mm:ss)
     * @param toDate optional filter by end date (ISO format: yyyy-MM-dd'T'HH:mm:ss)
     * @return paginated audit logs
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_MANAGER')")
    @GetMapping("/audit-logs")
    @Operation(summary = "Get audit logs", description = "Retrieves audit logs from Patient Service with pagination and filtering (Admin/Lab Manager only)")
    public ResponseEntity<Map<String, Object>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp,desc") String sort,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate
    ) {
        log.info("Retrieving audit logs from Patient Service - page: {}, size: {}, sort: {}, userId: {}, action: {}, entityName: {}, fromDate: {}, toDate: {}",
                page, size, sort, userId, action, entityName, fromDate, toDate);

        // Parse sort parameter (format: "field,direction")
        String[] sortParts = sort.split(",");
        String sortField = sortParts.length > 0 ? sortParts[0] : "timestamp";
        String sortDirection = sortParts.length > 1 ? sortParts[1] : "desc";
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
        Sort sortObj = Sort.by(direction, sortField);
        
        Pageable pageable = PageRequest.of(page, size, sortObj);

        // Build dynamic query using Specification
        Specification<AuditLog> spec = buildSpecification(userId, action, entityName, fromDate, toDate);
        Page<AuditLog> auditLogs = auditLogRepository.findAll(spec, pageable);

        // Convert to DTO
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);

        // Return in same format as IAM service
        Map<String, Object> result = new HashMap<>();
        result.put("status", HttpStatus.OK.value());
        result.put("message", "Success");
        result.put("data", response);

        return ResponseEntity.ok(result);
    }

    /**
     * Builds a JPA Specification for filtering audit logs.
     */
    private Specification<AuditLog> buildSpecification(Long userId, String action, String entityName, LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(cb.equal(root.get("actorId"), userId));
            }

            if (action != null && !action.isEmpty()) {
                predicates.add(cb.equal(root.get("actionType"), action));
            }

            if (entityName != null && !entityName.isEmpty()) {
                predicates.add(cb.equal(root.get("entityName"), entityName));
            }

            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), fromDate));
            }

            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), toDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Helper method to convert AuditLog entity to AuditLogResponse DTO.
     */
    private AuditLogResponse convertToResponse(AuditLog auditLog) {
        return AuditLogResponse.builder()
                .logId(auditLog.getId())
                .userId(auditLog.getActorId())
                .userEmail(null) // Patient service doesn't store email, will be filled by frontend if needed
                .userName(null) // Patient service doesn't store name, will be filled by frontend if needed
                .action(auditLog.getActionType())
                .logDetails(auditLog.getDescription())
                .createdAt(auditLog.getTimestamp())
                .entityName(auditLog.getEntityName())
                .entityId(auditLog.getEntityId())
                .build();
    }
}

