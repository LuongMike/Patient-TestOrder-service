package com.team4.patientservice.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.team4.patientservice.clients.IamClient;
import com.team4.patientservice.dto.*;
import com.team4.patientservice.dto.request.CreatePatientRequest;
import com.team4.patientservice.dto.response.UserResponse;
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

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientMedicalRecordRepository recordRepository;
    private final PatientMedicalRecordSpecification specBuilder;
    private final PatientLogService logService;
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

//    public PatientMedicalRecord createRecord(PatientMedicalRecord mr) {
//        // 1 Lấy token hiện tại từ request
//        String token = TokenContextHolder.getToken();
//
//        // 2 Lấy thông tin user từ IAM service
//        UserDTO user = iam.getUserByToken(token);
//
//        if (user == null) {
//            throw new ResponseStatusException(
//                    HttpStatus.UNAUTHORIZED,
//                    "Không tìm thấy user từ token"
//            );
//        }
//
//        // 3 Check user có role DOCTOR hay không
//        if (!user.getRoles().contains("DOCTOR")) {
//            throw new ResponseStatusException(
//                    HttpStatus.FORBIDDEN,
//                    "Bạn không có quyền DOCTOR để tạo record"
//            );
//        }
//
//        // 4 Tạo record mới
//        PatientMedicalRecord newmr = new PatientMedicalRecord();
//        newmr.setRecordDate(mr.getRecordDate());
//        newmr.setDiagnosis(mr.getDiagnosis());
//        newmr.setTestType(mr.getTestType());
//        newmr.setInstrumentUsed(mr.getInstrumentUsed());
//        newmr.setTestResultsAndInterpretation(mr.getTestResultsAndInterpretation());
//        newmr.setReagentBatchLot(mr.getReagentBatchLot());
//        newmr.setErrorsOrWarnings(mr.getErrorsOrWarnings());
//        newmr.setNotes(mr.getNotes());
//
//        //  Quan trọng: doctorId = userId từ JWT token
//        newmr.setDoctorId(user.getId());
//
//        newmr.setPatient(mr.getPatient());
//
//        return recordRepository.save(newmr);
//
//    }
//
//    public DocDTO getDoctor(Long id) {
//        DocDTO doctor = iam.getDocById(id);
//
//        if (doctor != null) {
//            System.out.println("Lấy doctor thành công: {}" + doctor);
//        } else {
//            System.out.println("ko dc");
//            ;
//        }
//        return doctor;
//    }
//
//    public DocDTO getDoctorFromToken() {
//        try {
//            String token = TokenContextHolder.getToken();
//            return iam.getDocByToken(token);
//
//        } catch (FeignException.Unauthorized ex) {
//            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token không hợp lệ", ex);
//
//        } catch (FeignException ex) {
//            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Lỗi IAM server", ex);
//        }
//    }
//    public void checkDoctorRole() {
//        String token = TokenContextHolder.getToken();
//        UserDTO user = iam.getUserByToken(token);
//
//        if (!user.getRoles().contains("DOCTOR")) {
//            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User không có role DOCTOR");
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