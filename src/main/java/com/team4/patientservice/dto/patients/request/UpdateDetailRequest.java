package com.team4.patientservice.dto.patients.request;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class UpdateDetailRequest {
    private Double valueNumeric;
    private String valueString;
    private String batch;
    private String lot;
}
