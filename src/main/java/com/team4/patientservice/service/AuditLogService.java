package com.team4.patientservice.service;

import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.AuditLog;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.PatientAccessLog;
import com.team4.patientservice.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveLog(ActionType action, String entityName, Long entityId, String description){
        Long userId = getUserIdFromToken();
        if (userId == null){
            log.warn("Unable to log Patient ID {} access because User ID not found", description);
            return;
        }

        //1, create object save log
        AuditLog logEntry = AuditLog.builder()
                .actorId(userId)
                .actionType(action.name())
                .entityName(entityName)
                .entityId(entityId)
                .description(description)
                .build();

        //2, save to db
        auditLogRepository.save(logEntry);
        log.info("Audit Log: User [{}] - [{}] {} (ID: {})", userId, action.name(), entityName, entityId);
    }

    private Long getUserIdFromToken(){
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof Jwt jwt){
                String subject = jwt.getSubject();
                return Long.parseLong(subject);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lấy User ID từ token", e);
        }
        return null;
    }
}
