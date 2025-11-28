package com.team4.patientservice.dto.result;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestResultDTO {
    private Long id;
    private String testCode;
    private String testName;
    private Double valueNumeric;
    private String valueString;
    private String unit;
    private String refRangeDisplay;
    private String flagCode;
    private Boolean isAbnormal;
    private Boolean isManuallyUpdated;
    private String testingMachine;
}
