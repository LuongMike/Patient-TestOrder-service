package com.team4.patientservice.repository;

import com.team4.patientservice.model.MedicalRecordAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicalRecordAccessLogRepository extends JpaRepository<MedicalRecordAccessLog, Long> {
}
