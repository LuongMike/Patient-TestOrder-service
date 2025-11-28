package com.team4.patientservice.dto.patients.request;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@RequiredArgsConstructor
public class TestOrderRequest {
    private List<Long> testParameterIds;
    private String testDate;
    private String notes;
}
