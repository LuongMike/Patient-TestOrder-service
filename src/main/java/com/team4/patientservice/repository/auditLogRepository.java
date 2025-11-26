package com.team4.patientservice.repository;

import com.team4.patientservice.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface auditLogRepository extends JpaRepository<AuditLog, Long> {
}
