package com.team4.patientservice.service.Patients;

import com.team4.patientservice.model.AuditLog;
import com.team4.patientservice.repository.auditLogRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Data
@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final auditLogRepository audiLogRepository;

    public void createAudiLog(Long userId, String action, LocalDateTime time, String description, Long actor){
        AuditLog newAudiLog = new AuditLog();
        newAudiLog.setUserId(userId);
        newAudiLog.setTimestamp(time);
        newAudiLog.setAction(action);
        newAudiLog.setDescription(description);
        newAudiLog.setActionId(actor);
        audiLogRepository.save(newAudiLog);
    }
}
