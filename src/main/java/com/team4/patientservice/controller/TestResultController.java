package com.team4.patientservice.controller;

import com.team4.patientservice.dto.result.ResultInputDTO;
import com.team4.patientservice.dto.result.TestResultDTO;
import com.team4.patientservice.service.TestResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
public class TestResultController {

    private final TestResultService testResultService;

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<TestResultDTO> updateResult(
            @PathVariable("id") Long resultId,
            @RequestBody ResultInputDTO input){
        // Mọi exception sẽ được GlobalExceptionHandler bắt tự động
        return ResponseEntity.ok(testResultService.updateResult(resultId, input));
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN', 'PATIENT')")
    public ResponseEntity<List<TestResultDTO>> getResultsByOrderId(@PathVariable("orderId") Long orderId) {
        return ResponseEntity.ok(testResultService.getResultsByOrderId(orderId));
    }
}