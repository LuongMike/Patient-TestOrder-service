package com.team4.patientservice.service;

import com.team4.patientservice.clients.IAMClient;
import com.team4.patientservice.dto.DocDTO;
import com.team4.patientservice.dto.PatientMedicalRecordDetailDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.PatientMedicalRecord;
import com.team4.patientservice.repository.PatientMedicalRecordRepository;
import com.team4.patientservice.specification.PatientMedicalRecordSpecification;
import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.print.Doc;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PatientMedicalRecordService {

    private final PatientMedicalRecordRepository recordRepository;
    private final PatientMedicalRecordSpecification specBuilder;
    private final MedicalRecordLogService logService;
    private final IAMClient iam;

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


        Specification<PatientMedicalRecord> spec = specBuilder.searchBy(search)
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

    public PatientMedicalRecord createRecord(PatientMedicalRecord mr) {
        DocDTO doc = iam.getDocById(mr.getDoctorId());
        PatientMedicalRecord newmr = new PatientMedicalRecord();
        newmr.setRecordDate(mr.getRecordDate());
        newmr.setDiagnosis(mr.getDiagnosis());
        newmr.setTestType(mr.getTestType());
        newmr.setInstrumentUsed(mr.getInstrumentUsed());
        newmr.setTestResultsAndInterpretation(mr.getTestResultsAndInterpretation());
        newmr.setReagentBatchLot(mr.getReagentBatchLot());
        newmr.setErrorsOrWarnings(mr.getErrorsOrWarnings());
        newmr.setNotes(mr.getNotes());
        newmr.setDoctorId(doc.getId());
        newmr.setPatient(mr.getPatient());
        return recordRepository.save(newmr);


    }

    public DocDTO getDoctor(Long id) {
        DocDTO doctor = iam.getDocById(id);

        if (doctor != null) {
            System.out.println("Lấy doctor thành công: {}" + doctor);
        } else {
            System.out.println("ko dc");
            ;
        }
        return doctor;
    }

    public DocDTO getDoctorFromToken(String token) {
        try {
            return iam.getDocByToken(token);
        } catch (FeignException.Unauthorized ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token không hợp lệ", ex);
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Lỗi IAM server", ex);
        }
    }
}