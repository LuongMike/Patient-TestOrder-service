package com.team4.patientservice.service;

import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.PatientAccessLog;
import com.team4.patientservice.repository.PatientAccessLogRepository;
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

    private final PatientAccessLogRepository accessLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logPatientAccess(Patient patient, ActionType actionType){

        Long userId = getUserIdFromToken();
        if (userId == null){
            log.warn("Unable to log Patient ID {} access because User ID not found", patient.getPatientId());
            return;
        }

        //1, create object save log
        PatientAccessLog logEntry = PatientAccessLog.builder()
                .accessedBy(userId)
                .actionType(actionType)
                .patient(patient)
                .build();

        //2, save to db
        accessLogRepository.save(logEntry);
        log.info("Ghi log thành công: User {} đã xem hồ sơ Patient {}", userId, patient.getPatientId());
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
