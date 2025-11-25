package com.team4.patientservice.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PatientMedicalRecordUpdateRequest {
    private String diagnosis;
    private String testType;
    private String instrumentUsed;
    private String testResultsAndInterpretation;
    private String reagentBatchLot;
    private String errorsOrWarnings;
    private String notes;

    // Optional fields (chỉ cập nhật nếu cần)
    private LocalDateTime recordDate;
    private Long doctorId;
}
