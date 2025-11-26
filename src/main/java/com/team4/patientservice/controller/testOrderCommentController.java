package com.team4.patientservice.controller;

import com.team4.patientservice.dto.patients.request.testOrderCommentRequest;
import com.team4.patientservice.dto.patients.response.testOrderCommentResponse;
import com.team4.patientservice.service.Patients.testOrderCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/test-order-comments")
@RequiredArgsConstructor
public class testOrderCommentController {
    private final testOrderCommentService testOrderCommentService;

    @PostMapping("/order/{orderId}")
    public ResponseEntity<testOrderCommentResponse> createCommentForTestOrder(
            @PathVariable Long orderId,
            @RequestBody testOrderCommentRequest request
    ) {
        return ResponseEntity.ok(
                testOrderCommentService.createCommentTestOrder(request, orderId)
        );
    }

    @PostMapping("/result-detail/{resultId}")
    public ResponseEntity<testOrderCommentResponse> createCommentForResultDetail(
            @PathVariable Long resultId,
            @RequestBody testOrderCommentRequest request
    ) {
        return ResponseEntity.ok(
                testOrderCommentService.createCommentTestResultDetail(request, resultId)
        );
    }

    @PatchMapping("/update-comment/{commentId}")
    public ResponseEntity<testOrderCommentResponse> updateComment(
            @PathVariable Long commentId,
            @RequestBody testOrderCommentRequest request
    ) {
        return ResponseEntity.ok(
                testOrderCommentService.updateComment(request, commentId)
        );
    }

    @GetMapping("/getAllCommentTestOrder/{testOrderId}")
    public ResponseEntity<List<testOrderCommentResponse>> getAllCommentTestOrder(
            @PathVariable Long testOrderId
    ){
        return ResponseEntity.ok(
                testOrderCommentService.getAllCommentTestOrder(testOrderId)
        );
    }

    @GetMapping("/getAllCommentTestResultDetail/{testResultDetailId}")
    public ResponseEntity<List<testOrderCommentResponse>> getAllCommentTestResultDetail(
            @PathVariable Long testResultDetailId
    ){
        return ResponseEntity.ok(
                testOrderCommentService.getAllCommentTestResultDetail(testResultDetailId)
        );
    }

    @DeleteMapping("/deleteComment/{commentId}")
    public ResponseEntity<String> deleteComment(
            @PathVariable Long commentId
    ){
        testOrderCommentService.deleteComment(commentId);
        return ResponseEntity.ok("Delete success");
    }
}
