package com.team4.patientservice.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.team4.patientservice.model.Gender;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequest {
    private String fullName;
    private String email;
    private String phoneNumber;
    private Gender gender;
    private Integer age;
    private String address;
    private LocalDate dateOfBirth;
    private String password;
    private String confirmPassword;
    @Setter
    private String roleName = "PATIENT";


}
