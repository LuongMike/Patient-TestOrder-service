package com.team4.patientservice.service;

import com.team4.patientservice.dto.request.UserRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.model.OrderStatus;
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
import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.specification.PatientSpecification;
import com.team4.patientservice.utils.getUserByIAM;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientSpecification patientSpec;
    private final AuditLogService auditLogService;
    private final TestOrderRepository testOrderRepository;
    private final getUserByIAM getUserByIAM;
    private final IAMClient iamClient;

    /**
     * 3.4.1.4 View All Patient Medical Records (Nâng cấp Search)
     * Lưu ý: Bạn cần sửa Controller để truyền thêm tham số vào hàm này
     */
    @Transactional(readOnly = true)
    public Page<PatientRecordListDTO> viewAllPatients(Pageable pageable, String search,
                                                      String testType, String machineName,
                                                      LocalDateTime fromDate, LocalDateTime toDate) {

        // 1. Kết hợp Search Keyword và Filter Nâng cao
        Specification<Patient> spec = Specification.where(patientSpec.search(search))
                .and(patientSpec.filterPatients(testType, machineName, fromDate, toDate));

        // 2. Query DB
        Page<Patient> patientPage = patientRepository.findAll(spec, pageable);

        // 3. Write Log
        // Note: Cân nhắc performance nếu page size quá lớn
        patientPage.getContent().forEach(patient ->
                auditLogService.saveLog(ActionType.VIEW, "PATIENT", patient.getId(), "Xem chi tiết hồ sơ bệnh nhân"));

        // 4. Map to DTO
        return patientPage.map(patient -> {
            // Lấy ngày khám gần nhất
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

        boolean hasPending = testOrderRepository.findByPatientId(recordId).stream()
                .anyMatch(order -> order.getStatus() == OrderStatus.PENDING);

        if (hasPending) {
            throw new IllegalStateException("Cannot delete patient linked to pending or ongoing test orders");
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

    /**
     * CẬP NHẬT LOGIC CREATE PATIENT (SAGA PATTERN - ROLLBACK THỦ CÔNG)
     */
    @Transactional
    public PatientInfoDTO createPatient(CreatePatientRequest request) {
        Long createdIamUserId = null;

        try {
            // --- B1: Gọi IAM-Service tạo User trước ---
            if (request.getUserRequest() != null) {
                UserRequest iamRequest = new UserRequest();
                iamRequest.setEmail(request.getUserRequest().getEmail());
                iamRequest.setPassword(request.getUserRequest().getPassword());
                iamRequest.setFullName(request.getUserRequest().getFullName());
                iamRequest.setPhoneNumber(request.getUserRequest().getPhoneNumber());
                iamRequest.setIdentifyNumber(request.getUserRequest().getIdentifyNumber());
                iamRequest.setGender(request.getUserRequest().getGender());
                iamRequest.setAge(request.getUserRequest().getAge());
                iamRequest.setAddress(request.getUserRequest().getAddress());
                iamRequest.setDateOfBirth(request.getUserRequest().getDateOfBirth());
                iamRequest.setConfirmPassword(request.getUserRequest().getConfirmPassword());
                iamRequest.setRoleName(request.getUserRequest().getRoleName());

                UserResponse userResponse = getUserByIAM.createUser(iamRequest);

                // Lưu lại ID vừa tạo để dùng cho bước sau hoặc rollback
                createdIamUserId = userResponse.getId();
            }

            // --- B2: Lưu Patient vào DB (Nếu bước này lỗi -> Nhảy xuống catch) ---
            Patient patient = new Patient();
            patient.setFullName(request.getFullName());
            patient.setDateOfBirth(request.getDateOfBirth());
            patient.setPhoneNumber(request.getPhoneNumber());
            patient.setGender(request.getGender());
            patient.setAddress(request.getAddress());
            patient.setEmail(request.getEmail());

            // Gán userId đã tạo ở bước 1 (nếu có)
            if (createdIamUserId != null) {
                patient.setUserId(createdIamUserId);
            }

            patient = patientRepository.save(patient);

            // --- B3: Trả về kết quả thành công ---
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

        } catch (Exception e) {
            // --- B4 (QUAN TRỌNG): COMPENSATING TRANSACTION (ROLLBACK) ---
            log.error("Lỗi khi tạo hồ sơ bệnh nhân: {}", e.getMessage());

            // Nếu đã lỡ tạo User bên IAM rồi mà lưu Patient thất bại -> Phải xóa User đó đi
            if (createdIamUserId != null) {
                try {
                    log.warn("Đang thực hiện Rollback: Xóa user ID {} bên IAM...", createdIamUserId);
                    iamClient.deleteUser(createdIamUserId);
                    log.info("Rollback thành công: Đã xóa user ID {} bên IAM.", createdIamUserId);
                } catch (Exception ex) {
                    // Đây là trường hợp rất xấu (lỗi mạng hoặc service IAM chết lúc đang rollback)
                    // Cần log lại kỹ để Admin xử lý thủ công
                    log.error("CRITICAL ERROR: Không thể Rollback user ID {} bên IAM. Dữ liệu đang không đồng bộ!", createdIamUserId, ex);
                }
            }
            throw new RuntimeException("Tạo bệnh nhân thất bại: " + e.getMessage(), e);
        }
    }
}