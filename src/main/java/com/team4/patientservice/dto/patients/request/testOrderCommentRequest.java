package com.team4.patientservice.dto.patients.request;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class testOrderCommentRequest {
    private String content;
    private Double rate;
}
