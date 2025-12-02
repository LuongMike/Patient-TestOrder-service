package com.team4.patientservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentByUser {
    private LocalDateTime createAt;
    private long testId;
    private String message;
    private double rate;
}
