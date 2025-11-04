package com.team4.patientservice.dto;

import com.team4.patientservice.model.PatientMedicalRecord;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class PatientMedicalRecordDetailDTO {
    private Long recordId;
    private LocalDateTime recordDate;
    private String diagnosis;
    private String testType;
    private String instrumentUsed;
    private String testResultsAndInterpretation;
    private String reagentBatchLot;
    private String errorsOrWarnings;
    private String notes;
    private Long doctorId;
    private LocalDateTime createdAt;

    private PatientInfoDTO patientInfo;

    public static PatientMedicalRecordDetailDTO fromEntity(PatientMedicalRecord record) {
        return PatientMedicalRecordDetailDTO.builder()
                .recordId(record.getRecordId())
                .recordDate(record.getRecordDate())
                .diagnosis(record.getDiagnosis())
                .testType(record.getTestType())
                .instrumentUsed(record.getInstrumentUsed())
                .testResultsAndInterpretation(record.getTestResultsAndInterpretation())
                .reagentBatchLot(record.getReagentBatchLot())
                .errorsOrWarnings(record.getErrorsOrWarnings())
                .notes(record.getNotes())
                .doctorId(record.getDoctorId())
                .createdAt(record.getCreatedAt())
                .patientInfo(PatientInfoDTO.fromPatient(record.getPatient())) // Sử dụng DTO lồng nhau
                .build();
    }
}
