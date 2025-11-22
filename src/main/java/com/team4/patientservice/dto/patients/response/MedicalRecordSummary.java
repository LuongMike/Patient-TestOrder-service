package com.team4.patientservice.dto.patients.response;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PACKAGE)
public class MedicalRecordSummary {
    Long recordId;
    String notes;
    String drugAllergies;
    String surgicalHistory;
    String chronicDiseases;
    String currentMedication;
    String lifestyle;
    boolean is_active;
}
