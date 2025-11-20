package com.team4.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;               // userId
    private String email;
    private String fullName;
    private String roles;    // ví dụ: ["DOCTOR", "ADMIN"]
}