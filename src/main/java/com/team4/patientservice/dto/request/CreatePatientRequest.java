package com.team4.patientservice.dto.request;

import com.team4.patientservice.model.Gender;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class CreatePatientRequest {
    private String fullName;
    private LocalDateTime dateOfBirth;
    private String phoneNumber;
    private Gender gender;
    private String address;
    private String email;
    private UserRequest userRequest = new UserRequest();

}
