package com.team4.patientservice.service;

import com.team4.patientservice.dto.user.request.userRequest;
import com.team4.patientservice.dto.user.response.userResponse;
import com.team4.patientservice.repository.IAMClient;
import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientInfoDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.dto.TestOrderHistoryDTO;
import com.team4.patientservice.dto.request.CreatePatientRequest;
import com.team4.patientservice.dto.request.PatientUpdateRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.model.ActionType;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.repository.PatientRepository;
import com.team4.patientservice.specification.PatientSpecification;
import com.team4.patientservice.utils.getUserByIAM;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final getUserByIAM getUserByIAM;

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
                auditLogService.saveLog(ActionType.VIEW, "PATIENT", patient.getId(), "Xem chi tiết hồ sơ bệnh nhân"));

        //3, map to DTO
        return patientPage.map(patient -> {
            //Calculate the date of the last discovery
            LocalDateTime lastVisit = null;
            if (patient.getTestOrders() != null && !patient.getTestOrders().isEmpty()) {
                lastVisit = patient.getTestOrders().stream()
                        .map(TestOrder::getCreatedAt)
                        .max(Comparator.naturalOrder())
                        .orElse(null);
            }

            return PatientRecordListDTO.builder()
                    .patientId(patient.getId())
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
    public PatientDetailDTO getPatientDetail(Long patientId) {
        //1, find patient
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Not found patient id: " + patientId));

        //2, write log
        auditLogService.saveLog(ActionType.VIEW, "PATIENT", patient.getId(), "Patient access: VIEW");

        //3, Convert history TestOrder
        List<TestOrderHistoryDTO> history = List.of();
        if (patient.getTestOrders() != null) {
            history = patient.getTestOrders().stream()
                    .sorted(Comparator.comparing(TestOrder::getCreatedAt).reversed()) // Sort newest to top
                    .map(order -> TestOrderHistoryDTO.builder()
                            .testOrderId(order.getTestOrderId())
                            .testType(order.getNotes())
                            .diagnosis(null)
                            .status(order.getStatus() != null ? order.getStatus().name() : null)
                            .createdOn(order.getCreatedAt())
                            .doctorId(order.getCreatorUserId())
                            .build())
                    .collect(Collectors.toList());
        }
        //4, return DTO
        return PatientDetailDTO.builder()
                .patientId(patient.getId())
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
    public void deletePatient(Long recordId, boolean softDelete) {
        Patient patient = patientRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Not found patient id: " + recordId));

        // Prevent deletion if patient has pending/ongoing test orders
        try {
            if (testOrderServiceClient.hasPendingOrOngoingOrders(recordId)) {
                throw new IllegalStateException("Cannot delete patient linked to pending or ongoing test orders");
            }
        } catch (IllegalStateException e) {
            // Propagate service-level failures as conflict to avoid accidental deletion
            throw new IllegalStateException(e.getMessage(), e);
        }

        // Log deletion action BEFORE removing/archiving the record
        auditLogService.saveLog(ActionType.DELETE, "PATIENT", patient.getId(), "Patient access: DELETE");

        if (softDelete) {
            patient.setArchived(true);
            patient.setArchivedAt(LocalDateTime.now());
            Long currentUser = getCurrentUserId();
            patient.setArchivedBy(currentUser);
            patientRepository.save(patient);
        } else {
            patientRepository.delete(patient);
        }
    }

    private Long getCurrentUserId() {
        try {
            Object principal = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
                return Long.parseLong(jwt.getSubject());
            }
        } catch (Exception e) {
            // ignore and return null
        }
        return null;
    }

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
        auditLogService.saveLog(ActionType.UPDATE, "PATIENT", patient.getId(), "Patient access: UPDATE");

        return patientRepository.save(patient);


    }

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
        if (request.getUserRequest() != null) {
            // Convert UserRequest to userRequest
            userRequest iamRequest = userRequest.builder()
                    .email(request.getUserRequest().getEmail())
                    .password(request.getUserRequest().getPassword())
                    .fullName(request.getUserRequest().getFullName())
                    .phoneNumber(request.getUserRequest().getPhoneNumber())
                    .identifyNumber(request.getUserRequest().getIdentifyNumber())
                    .gender(request.getUserRequest().getGender() != null ? request.getUserRequest().getGender().name() : null)
                    .age(request.getUserRequest().getAge())
                    .address(request.getUserRequest().getAddress())
                    .dateOfBirth(request.getUserRequest().getDateOfBirth() != null ?
                            java.sql.Date.valueOf(request.getUserRequest().getDateOfBirth()) : null)
                    .confirmPassword(request.getUserRequest().getConfirmPassword())
                    .roleCode(request.getUserRequest().getRoleName())
                    .build();
            userResponse userResponse = getUserByIAM.createUser(iamRequest);
            // --- B3: Gán userId trả về cho patient ---
            patient.setUserId(userResponse.getId());
            patientRepository.save(patient);
        }
            // --- B4: Tạo DTO trả ra ---
            return PatientInfoDTO.builder()
                    .patientId(patient.getId())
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