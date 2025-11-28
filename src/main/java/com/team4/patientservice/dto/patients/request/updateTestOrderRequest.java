package com.team4.patientservice.dto.patients.request;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class updateTestOrderRequest {
    private List<Long> testParameterIds;

    private String testDate;

    private String notes;

    private Long reviewer_user_id;
}
