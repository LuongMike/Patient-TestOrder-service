package com.team4.patientservice.dto.response;

import com.team4.patientservice.model.Gender;
import lombok.*;

import java.time.LocalDate;



@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long id;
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
    private String roleName;


}
