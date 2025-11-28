package com.team4.patientservice.dto.patients.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class testOrderCommentResponse {
    private String content;
    private Double rate;
    private Long commentId;
    private boolean status;
    private LocalDateTime updateAt;
}
