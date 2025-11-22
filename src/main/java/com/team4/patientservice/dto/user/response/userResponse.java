package com.team4.patientservice.dto.user.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class userResponse {
    Long id;
    String email;
    String password;
    String fullName;
    String phoneNumber;
    String identifyNumber;
    String gender;
    Boolean userIsActivated;
    int age;
    String address;
    Date dateOfBirth;
    Date lastActive;
}

