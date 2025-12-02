package com.team4.patientservice.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
public class CreateCommentResponse {
    private long testOrderId;
    private LocalDateTime createAt;
    private long userId;
    private String message;
    private double rate;
}
