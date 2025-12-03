package com.team4.patientservice.dto;

import com.team4.patientservice.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestOrderExcelDTO {

    private Long id;
    private String patientName;
    private String gender;
    private LocalDateTime dob;
    private String phone;

    private OrderStatus status;

    private Long createdBy;
    private LocalDateTime createdOn;

    private String runBy;
    private LocalDateTime runOn;
}
