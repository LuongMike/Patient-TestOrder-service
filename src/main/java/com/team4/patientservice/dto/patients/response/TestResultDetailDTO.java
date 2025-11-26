package com.team4.patientservice.dto.patients.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResultDetailDTO {
    private Long id;

    private String testCode;
    private String testName;

    private Double valueNumeric;
    private String valueString;
    private String batch;
    private String lot;

    private String unit;

    private String refRangeDisplay;

    private Boolean isAbnormal;
    private String flagCode;

    private Boolean isManuallyUpdated;
    private String testingMachine;
}
