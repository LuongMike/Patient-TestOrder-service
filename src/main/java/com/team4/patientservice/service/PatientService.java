package com.team4.patientservice.service;

import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.dto.TestOrderHistoryDTO;
import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.repository.PatientRepository;
import com.team4.patientservice.specification.PatientSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientSpecification patientSpec;
    private final AuditLogService auditLogService;


    /**
     * 3.4.1.4 View All Patient Medical Records
     */
    @Transactional(readOnly = true)
    public Page<PatientRecordListDTO> viewAllPatients(Pageable pageable, String search) {

        //1, Query patient list from DB
        Page<Patient> patientPage = patientRepository.findAll(patientSpec.search(search), pageable);

        //2, write log
        //Note: This may slow down if the page is too large, but ensures medical confidentiality is adhered to.
        patientPage.getContent().forEach(patient ->
                auditLogService.logPatientAccess(patient, ActionType.VIEW));

        //3, map to DTO
        return patientPage.map(patient -> {
            //Calculate the date of the last discovery
            LocalDateTime lastVisit = null;
            if (patient.getTestOrders() != null && !patient.getTestOrders().isEmpty()){
                lastVisit = patient.getTestOrders().stream()
                        .map(TestOrder::getCreatedOn)
                        .max(Comparator.naturalOrder())
                        .orElse(null);
            }

            return PatientRecordListDTO.builder()
                    .patientId(patient.getPatientId())
                    .fullName(patient.getFullName())
                    .dateOfBirth(patient.getDateOfBirth())
                    .phoneNumber(patient.getPhoneNumber())
                    .email(patient.getEmail())
                    .lastTestDate(lastVisit)
                    .build();
        });
    }

    /**
     * API 2: GET /api/patients/{id}
     * View patient details + Examination history
     */
    @Transactional(readOnly = true)
    public PatientDetailDTO getPatientDetail(Long patientId){
        //1, find patient
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Not found patient id: " + patientId));

        //2, write log
        auditLogService.logPatientAccess(patient, ActionType.VIEW);

        //3, Convert history TestOrder
        List<TestOrderHistoryDTO> history = List.of();
        if (patient.getTestOrders() != null){
            history = patient.getTestOrders().stream()
                    .sorted(Comparator.comparing(TestOrder::getCreatedOn).reversed()) // Sort newest to top
                    .map(order -> TestOrderHistoryDTO.builder()
                            .testOrderId(order.getTestOrderId())
                            .testType(order.getTestType())
                            .diagnosis(order.getDiagnosis())
                            .status(order.getStatus())
                            .createdOn(order.getCreatedOn())
                            .doctorId(order.getDoctorId())
                            .build())
            .collect(Collectors.toList());
        }
        //4, return DTO
        return PatientDetailDTO.builder()
                .patientId(patient.getPatientId())
                .fullName(patient.getFullName())
                .dateOfBirth(patient.getDateOfBirth())
                .gender(patient.getGender() != null ? patient.getGender().name() : null)
                .phoneNumber(patient.getPhoneNumber())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .userId(patient.getUserId())
                .history(history)
                .build();
    }

}