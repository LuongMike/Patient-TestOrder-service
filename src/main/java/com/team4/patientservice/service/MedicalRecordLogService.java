package com.team4.patientservice.service;

import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.MedicalRecordAccessLog;
import com.team4.patientservice.model.PatientMedicalRecord;
import com.team4.patientservice.repository.MedicalRecordAccessLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalRecordLogService {
    private final MedicalRecordAccessLogRepository logRepository;

    public void logAccess(ActionType actionType, PatientMedicalRecord record){
        Long userId = getUserIdFromToken();
        if (userId == null){
            log.warn("Cannot log access for unknown user for record ID: {}", record.getRecordId());
            return;
        }

        MedicalRecordAccessLog log = MedicalRecordAccessLog.builder()
                .accessedBy(userId)
                .actionType(actionType)
                .patientMedicalRecord(record)
                .build();

        logRepository.save(log);
    }

    private Long getUserIdFromToken(){
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            if (principal instanceof Jwt){
                Jwt jwt = (Jwt) principal;
                String subject = jwt.getSubject(); // Take userid from token
                return Long.parseLong(subject);
            }
        } catch (Exception e){
            log.error("Could not parse User ID from JWT token", e);
            return null;
        }
        return null;
    }
}
