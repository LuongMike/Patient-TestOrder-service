package com.team4.patientservice.dto.request;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class CreateCommentRequest {
    private long testOrderId;
    private String message;
    private double rate;
}
