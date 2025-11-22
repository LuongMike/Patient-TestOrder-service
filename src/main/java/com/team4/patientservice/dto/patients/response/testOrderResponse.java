package com.team4.patientservice.dto.patients.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.team4.patientservice.model.enumEntity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class testOrderResponse {
    private Long testOrderId;
    private Long patientId;
    private Long creatorUserId;
    private Long conductorUserId;

    private String notes;
    private OrderStatus status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime testDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedDate;
}
