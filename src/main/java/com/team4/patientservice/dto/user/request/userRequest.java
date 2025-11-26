package com.team4.patientservice.dto.user.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class userRequest {
    String email;
    String password;
    String fullName;
    String phoneNumber;
    String identifyNumber;
    String gender;
    int age;
    String address;
    Date dateOfBirth;
    Date lastActive;
    String confirmPassword;
    String roleCode;
}

