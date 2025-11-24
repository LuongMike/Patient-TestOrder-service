package com.team4.patientservice.dto.request;

import com.team4.patientservice.model.Gender;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PatientUpdateRequest {
    private String fullName;
    private LocalDateTime dateOfBirth;
    private String phoneNumber;
    private String email;
    private Long userId;
    private Gender gender;
    private String address;
}