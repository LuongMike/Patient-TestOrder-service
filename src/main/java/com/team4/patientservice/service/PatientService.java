package com.team4.patientservice.service;

import com.team4.patientservice.clients.IamClient;
import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientInfoDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.dto.TestOrderHistoryDTO;
import com.team4.patientservice.dto.request.CreatePatientRequest;
import com.team4.patientservice.dto.request.PatientUpdateRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.PatientAccessLog;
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
    private final TestOrderServiceClient testOrderServiceClient;
    private final IamClient iam;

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

    @Transactional
    public void deletePatient(Long recordId, boolean softDelete){
        Patient patient = patientRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Not found patient id: " + recordId));

        // Prevent deletion if patient has pending/ongoing test orders
        try {
            if (testOrderServiceClient.hasPendingOrOngoingOrders(recordId)){
                throw new IllegalStateException("Cannot delete patient linked to pending or ongoing test orders");
            }
        } catch (IllegalStateException e){
            // Propagate service-level failures as conflict to avoid accidental deletion
            throw new IllegalStateException(e.getMessage(), e);
        }

        // Log deletion action BEFORE removing/archiving the record
        auditLogService.logPatientAccess(patient, ActionType.DELETE);

        if (softDelete){
            patient.setArchived(true);
            patient.setArchivedAt(LocalDateTime.now());
            Long currentUser = getCurrentUserId();
            patient.setArchivedBy(currentUser);
            patientRepository.save(patient);
        } else {
            patientRepository.delete(patient);
        }
    }

    private Long getCurrentUserId(){
        try {
            Object principal = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof org.springframework.security.oauth2.jwt.Jwt jwt){
                return Long.parseLong(jwt.getSubject());
            }
        } catch (Exception e){
            // ignore and return null
        }
        return null;
    }

//    public PatientMedicalRecord updateRecord(Long recordId, PatientMedicalRecordUpdateRequest request) {
//        // Tìm record hiện tại
//        PatientMedicalRecord record = recordRepository.findById(recordId)
//                .orElseThrow(() -> new RuntimeException("Medical record not found"));
//
//        // Chỉ cập nhật các field được phép
//        if (request.getDiagnosis() != null)
//            record.setDiagnosis(request.getDiagnosis());
//        if (request.getTestType() != null)
//            record.setTestType(request.getTestType());
//        if (request.getInstrumentUsed() != null)
//            record.setInstrumentUsed(request.getInstrumentUsed());
//        if (request.getTestResultsAndInterpretation() != null)
//            record.setTestResultsAndInterpretation(request.getTestResultsAndInterpretation());
//        if (request.getReagentBatchLot() != null)
//            record.setReagentBatchLot(request.getReagentBatchLot());
//        if (request.getErrorsOrWarnings() != null)
//            record.setErrorsOrWarnings(request.getErrorsOrWarnings());
//        if (request.getNotes() != null)
//            record.setNotes(request.getNotes());
//        if (request.getRecordDate() != null)
//            record.setRecordDate(request.getRecordDate());
//        if (request.getDoctorId() != null)
//            record.setDoctorId(request.getDoctorId());
//
//        // Lưu lại record đã update
//        return recordRepository.save(record);
//    }

    public Patient updatePatient(Long patientId, PatientUpdateRequest request) {
        // Tìm patient cần update
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));




        // Update các field nếu request có truyền vào (not null)
        if (request.getFullName() != null)
            patient.setFullName(request.getFullName());

        if (request.getDateOfBirth() != null)
            patient.setDateOfBirth(request.getDateOfBirth());

        if (request.getPhoneNumber() != null)
            patient.setPhoneNumber(request.getPhoneNumber());

        if (request.getEmail() != null)
            patient.setEmail(request.getEmail());

        if (request.getUserId() != null)
            patient.setUserId(request.getUserId());

        if (request.getGender() != null)
            patient.setGender(request.getGender());

        if (request.getAddress() != null)
            patient.setAddress(request.getAddress());

        // createdAt không được update vì có updatable = false

        auditLogService.logPatientAccess(patient, ActionType.UPDATE);



        return patientRepository.save(patient);


    }



//    @Transactional
//    public void deleteRecord(Long recordId, boolean softDelete){
//        PatientMedicalRecord record = recordRepository.findById(recordId)
//                .orElseThrow(() -> new EntityNotFoundException("Medical record not found"));
//
//        // Prevent deletion if record is linked to pending test orders
//        if (hasLinkedPendingTestOrders(record)){
//            throw new IllegalStateException("Cannot delete medical record linked to pending test orders");
//        }
//
//        // Log deletion action BEFORE removing/archiving the record
//        logService.logAccess(ActionType.DELETE, record);
//
//        if (softDelete){
//            record.setArchived(true);
//            record.setArchivedAt(LocalDateTime.now());
//            recordRepository.save(record);
//        } else {
//            recordRepository.delete(record);
//        }
//    }

//    /**
//     * Placeholder for checking linked pending test orders.
//     * Currently always returns false.
//     * TODO: integrate with Test Order service / repository to enforce this rule.
//     */
//    private final TestOrderServiceClient testOrderServiceClient;
//
//    private boolean hasLinkedPendingTestOrders(PatientMedicalRecord record){
//        Long recordId = record.getRecordId();
//        try {
//            return testOrderServiceClient.hasPendingOrOngoingOrders(recordId);
//        } catch (IllegalStateException e){
//            // Prevent deletion if we cannot verify linked orders to avoid accidental data loss
//            throw new IllegalStateException("Cannot verify linked test orders: " + e.getMessage());
//        }
//    }
public PatientInfoDTO createPatient(CreatePatientRequest request) {

    // --- B1: Lưu patient trước ---
    Patient patient = new Patient();
    patient.setFullName(request.getFullName());
    patient.setDateOfBirth(request.getDateOfBirth());
    patient.setPhoneNumber(request.getPhoneNumber());
    patient.setGender(request.getGender());
    patient.setAddress(request.getAddress());
    patient.setEmail(request.getEmail());
    patient = patientRepository.save(patient);



    // --- B2: Gọi IAM-Service tạo User ---
    UserResponse userResponse = new UserResponse();
    userResponse.setRoleName("PATIENT");
    iam.createUser(request.getUserRequest());
    // --- B3: Gán userId trả về cho patient ---
    patient.setUserId(userResponse.getId());
    patientRepository.save(patient);

    // --- B4: Tạo DTO trả ra ---
    return PatientInfoDTO.builder()
            .patientId(patient.getPatientId())
            .fullName(patient.getFullName())
            .dateOfBirth(patient.getDateOfBirth())
            .phoneNumber(patient.getPhoneNumber())
            .email(patient.getEmail())
            .gender(patient.getGender())
            .address(patient.getAddress())
            .userId(patient.getUserId())
            .build();

}
}