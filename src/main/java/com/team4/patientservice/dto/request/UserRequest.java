package com.team4.patientservice.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.team4.patientservice.model.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
    private String fullName;
    private String email;
    private String phoneNumber;
    private String identifyNumber;
    private Gender gender;
    private Integer age;
    private String address;
    private LocalDate dateOfBirth;
    private String password;
    private String confirmPassword;
    @Setter
    @JsonIgnore
    private String roleName;


}
