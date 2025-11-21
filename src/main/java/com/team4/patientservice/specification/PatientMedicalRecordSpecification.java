package com.team4.patientservice.specification;

import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.PatientMedicalRecord;

import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class PatientMedicalRecordSpecification {
    /**
     * Search by name, Patient ID (Mô tả 3.4.1.4)
     */
    public Specification<PatientMedicalRecord> searchBy(String searchTerm){
        if (searchTerm == null || searchTerm.isEmpty()){
            return ((root, query, criteriaBuilder) -> criteriaBuilder.conjunction()); // Trả về "true" (không lọc)
        }
        return (root, query, criteriaBuilder) -> {
            Join<PatientMedicalRecord, Patient> patientJoin = root.join("patient");
            String likePattern = "%" + searchTerm.toLowerCase() + "%";

            Long patientId = null;
            try {
                patientId = Long.parseLong(searchTerm);
            } catch (NumberFormatException e){}

            if (patientId != null){
                return criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(patientJoin.get("fullName")),likePattern),
                        criteriaBuilder.equal(patientJoin.get("patientId"),patientId)
                );
            } else {
                return criteriaBuilder.like(criteriaBuilder.lower(patientJoin.get("fullName")),likePattern);
            }
        };
    }

    /**
     * Search... by date of visit (Mô tả 3.4.1.4)
     * (Sử dụng trường recordDate của ERD)
     */
    public Specification<PatientMedicalRecord> visitDateIs(LocalDate visitDate){
        if (visitDate == null) {
            return ((root, query, criteriaBuilder) -> criteriaBuilder.conjunction());
        }
        LocalDateTime startOfDay = visitDate.atStartOfDay();
        LocalDateTime endOfDay = visitDate.atTime(LocalTime.MAX);
        return ((root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("recordDate"),startOfDay,endOfDay));
    }

    /**
     * Filter results by test type (Mô tả 3.4.1.4)
     */
    public Specification<PatientMedicalRecord> testTypeIs(String testType){
        if (testType == null|| testType.isEmpty()){
            return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("testType"),testType);
    }

    /**
     * Filter results by... the instrument used (Mô tả 3.4.1.4)
     */
    public Specification<PatientMedicalRecord> instrumentIs(String instrument){
        if (instrument == null || instrument.isEmpty()){
            return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("instrumentUsed"), instrument);
    }

    /**
     * Filter results by... date range (Mô tả 3.4.1.4)
     */
    public Specification<PatientMedicalRecord> dateRange(LocalDate startDate, LocalDate endDate){
        if (startDate == null || endDate == null){
            return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        return (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("recordDate"),start,end);
    }

    /**
     * Exclude archived (soft-deleted) records from default queries
     */
    public Specification<PatientMedicalRecord> notArchived(){
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("archived"), false);
    }


}
