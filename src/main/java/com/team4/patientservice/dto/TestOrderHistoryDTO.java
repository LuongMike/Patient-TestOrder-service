package com.team4.patientservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TestOrderHistoryDTO {
    private Long testOrderId;
    private String testType;
    private String diagnosis;
    private String status;
    private LocalDateTime createdOn;
    private Long doctorId;
}
