package com.team4.patientservice.dto.result;

import lombok.Data;

@Data
public class ResultInputDTO {
    private Double valueNumeric;
    private String valueString;
    private String batch;
    private String lotNumber;
    private Boolean isAbnormal;
    private Boolean isManuallyUpdated;
}
