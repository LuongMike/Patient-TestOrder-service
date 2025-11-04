package com.team4.patientservice.repository;

import com.team4.patientservice.model.PatientMedicalRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientMedicalRecordRepository extends JpaRepository<PatientMedicalRecord, Long>, JpaSpecificationExecutor<PatientMedicalRecord> {
    @Override
    @EntityGraph(attributePaths = {"patient"})
    Page<PatientMedicalRecord> findAll(Specification<PatientMedicalRecord> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"patient"})
    Optional<PatientMedicalRecord> findById(Long recordId);
}
