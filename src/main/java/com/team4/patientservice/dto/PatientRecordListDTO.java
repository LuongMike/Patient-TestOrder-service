package com.team4.patientservice.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class PatientRecordListDTO {
    private Long patientId;
    private String fullName;
    private LocalDateTime dateOfBirth;
    private String phoneNumber;
    private String email;
    private LocalDateTime lastTestDate;
}
