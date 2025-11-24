package com.team4.patientservice.repository;

import com.team4.patientservice.model.PatientAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientAccessLogRepository extends JpaRepository<PatientAccessLog, Long> {
}
