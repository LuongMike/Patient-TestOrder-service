package com.team4.patientservice.controller;

import com.team4.patientservice.dto.patients.request.UpdateDetailRequest;
import com.team4.patientservice.dto.patients.response.TestResultDetailDTO;
import com.team4.patientservice.model.TestOrderEntity.TestResultDetail;
import com.team4.patientservice.service.Patients.testResultDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/test_result")
@RestController
public class testResultDetailController {

    private final testResultDetailService testResultDetailService;

    @PatchMapping("/updateTestResult/{detailId}")
    public ResponseEntity<TestResultDetailDTO> updateTestResultDetail(
            @PathVariable Long detailId,
            @RequestBody UpdateDetailRequest request) {

        TestResultDetail updatedDetail = testResultDetailService.updateDetail(detailId, request);

        return ResponseEntity.ok(testResultDetailService.mapToDTO(updatedDetail));
    }

    @GetMapping("/order/{testOrderId}")
    public ResponseEntity<List<TestResultDetailDTO>> getAllDetailsByTestOrder(
            @PathVariable Long testOrderId
    ) {
        List<TestResultDetailDTO> dtoList = testResultDetailService.getAllTestResultDetailByIdTestOrder(testOrderId);
        return ResponseEntity.ok(dtoList);
    }
}
