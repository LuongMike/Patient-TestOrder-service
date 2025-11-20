package com.team4.patientservice.service;

import com.team4.patientservice.dto.PatientMedicalRecordDetailDTO;
import com.team4.patientservice.dto.PatientMedicalRecordUpdateRequest;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.PatientMedicalRecord;
import com.team4.patientservice.repository.PatientMedicalRecordRepository;
import com.team4.patientservice.repository.PatientRepository;
import com.team4.patientservice.specification.PatientMedicalRecordSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PatientMedicalRecordService {

    private final PatientMedicalRecordRepository recordRepository;
    private final PatientMedicalRecordSpecification specBuilder;
    private final MedicalRecordLogService logService;
    private final IamClient iam;
    private final PatientRepository patientRepository;

    /**
     * 3.4.1.4 View All Patient Medical Records
     */
    @Transactional
    public Page<PatientRecordListDTO> viewAllRecords(
            Pageable pageable,
            String search,
            LocalDate visitDate,
            String testType,
            String instrument,
            LocalDate startDate,
            LocalDate endDate) {


        Specification<PatientMedicalRecord> spec = specBuilder.notArchived()
            .and(specBuilder.searchBy(search))
            .and(specBuilder.testTypeIs(testType))
            .and(specBuilder.instrumentIs(instrument))
            .and(specBuilder.visitDateIs(visitDate))
            .and(specBuilder.dateRange(startDate, endDate));
        // ======================================

        // Thực thi query
        Page<PatientMedicalRecord> recordsPage = recordRepository.findAll(spec, pageable);

        // Yêu cầu: "Every access to patient records is logged"
        recordsPage.getContent().forEach(record -> {
            logService.logAccess(ActionType.VIEW, record);
        });

        // Map sang DTO
        return recordsPage.map(this::convertToDTO);
    }

    @Transactional
    public PatientMedicalRecordDetailDTO getRecordById(Long recordId) {
        PatientMedicalRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Not found record of patient"));

        logService.logAccess(ActionType.VIEW, record);

        return PatientMedicalRecordDetailDTO.fromEntity(record);
    }


    private PatientRecordListDTO convertToDTO(PatientMedicalRecord record) {
        return PatientRecordListDTO.builder()
                .patientId(record.getPatient().getPatientId())
                .fullName(record.getPatient().getFullName())
                .dateOfBirth(record.getPatient().getDateOfBirth())
                .lastTestDate(record.getRecordDate())
                .build();
    }

    public PatientMedicalRecord updateRecord(Long recordId, PatientMedicalRecordUpdateRequest request) {
        // Tìm record hiện tại
        PatientMedicalRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Medical record not found"));

        // Chỉ cập nhật các field được phép
        if (request.getDiagnosis() != null)
            record.setDiagnosis(request.getDiagnosis());
        if (request.getTestType() != null)
            record.setTestType(request.getTestType());
        if (request.getInstrumentUsed() != null)
            record.setInstrumentUsed(request.getInstrumentUsed());
        if (request.getTestResultsAndInterpretation() != null)
            record.setTestResultsAndInterpretation(request.getTestResultsAndInterpretation());
        if (request.getReagentBatchLot() != null)
            record.setReagentBatchLot(request.getReagentBatchLot());
        if (request.getErrorsOrWarnings() != null)
            record.setErrorsOrWarnings(request.getErrorsOrWarnings());
        if (request.getNotes() != null)
            record.setNotes(request.getNotes());
        if (request.getRecordDate() != null)
            record.setRecordDate(request.getRecordDate());
        if (request.getDoctorId() != null)
            record.setDoctorId(request.getDoctorId());

        // Lưu lại record đã update
        return recordRepository.save(record);
    }

    @Transactional
    public void deleteRecord(Long recordId, boolean softDelete){
        PatientMedicalRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Medical record not found"));

        // Prevent deletion if record is linked to pending test orders
        if (hasLinkedPendingTestOrders(record)){
            throw new IllegalStateException("Cannot delete medical record linked to pending test orders");
        }

        // Log deletion action BEFORE removing/archiving the record
        logService.logAccess(ActionType.DELETE, record);

        if (softDelete){
            record.setArchived(true);
            record.setArchivedAt(LocalDateTime.now());
            recordRepository.save(record);
        } else {
            recordRepository.delete(record);
        }
    }

    /**
     * Placeholder for checking linked pending test orders.
     * Currently always returns false.
     * TODO: integrate with Test Order service / repository to enforce this rule.
     */
    private final TestOrderServiceClient testOrderServiceClient;

    private boolean hasLinkedPendingTestOrders(PatientMedicalRecord record){
        Long recordId = record.getRecordId();
        try {
            return testOrderServiceClient.hasPendingOrOngoingOrders(recordId);
        } catch (IllegalStateException e){
            // Prevent deletion if we cannot verify linked orders to avoid accidental data loss
            throw new IllegalStateException("Cannot verify linked test orders: " + e.getMessage());
        }
    }
}