package com.team4.patientservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PatientDetailDTO {
    private Long patientId;
    private String fullName;
    private LocalDateTime dateOfBirth;
    private String gender;
    private String phoneNumber;
    private String email;
    private String address;
    private Long userId;

    private List<TestOrderHistoryDTO> history;
}
