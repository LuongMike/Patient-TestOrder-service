package com.team4.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for AuditLog response from Patient Service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private Long logId;
    private Long userId;
    private String userEmail;
    private String userName;
    private String action;
    private String logDetails;
    private LocalDateTime createdAt;
    
    // Additional fields from patient service
    private String entityName; // PATIENT, TEST_ORDER, etc.
    private Long entityId;
}

