package com.team4.patientservice.controller;

import com.team4.patientservice.dto.result.ResultInputDTO;
import com.team4.patientservice.dto.result.TestResultDTO;
import com.team4.patientservice.service.TestResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
public class TestResultController {

    private final TestResultService testResultService;

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateResult(
            @PathVariable("id") Long resultId,
            @RequestBody ResultInputDTO input){
        try {
            TestResultDTO result = testResultService.updateResult(resultId,input);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getResultsByOrderId(@PathVariable("orderId") Long orderId) {
        try {
            List<TestResultDTO> results = testResultService.getResultsByOrderId(orderId);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
