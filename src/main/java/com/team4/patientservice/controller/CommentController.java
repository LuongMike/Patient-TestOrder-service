package com.team4.patientservice.controller;

import com.team4.patientservice.dto.request.CreateCommentRequest;
import com.team4.patientservice.dto.request.UpdateCommentRequest;
import com.team4.patientservice.dto.response.CommentByTest;
import com.team4.patientservice.dto.response.CommentByUser;
import com.team4.patientservice.dto.response.CreateCommentResponse;
import com.team4.patientservice.model.Comment;
import com.team4.patientservice.service.CommentService;
import com.team4.patientservice.utils.getUserByIAM;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    private final getUserByIAM user;

    @GetMapping("test/{testId}")
    @PreAuthorize("isAuthenticated()")
    public List<CommentByTest> getCommentsByTestId (@PathVariable long testId){
        return commentService.getCommentByTestId(testId);
    }

    @GetMapping("user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public List<CommentByUser> getCommentByUserId(@PathVariable long userId){
        return  commentService.getCommentByUserId(userId);
    }
    
    @DeleteMapping("/{testId}/{createAt}")
    @PreAuthorize("hasRole('ADMIN') or isAuthenticated()")
    public String deleteComment(
            @PathVariable long testId, 
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createAt){
        commentService.deleteComment(testId, createAt);
        return "Delete Successfully";
    }
    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CreateCommentResponse> createComment(@RequestBody CreateCommentRequest createCommentRequest) {
        Comment newComment = commentService.createComment(createCommentRequest);
        CreateCommentResponse response = CreateCommentResponse.builder()
                .testOrderId(newComment.getTestOrder().getTestOrderId())
                .createAt(newComment.getCreateAt())
                .userId(user.getUserByToken().getId())
                .message(newComment.getMessage())
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @PutMapping("/{testOrderId}/{createdAt}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> updateComment(
            @PathVariable Long testOrderId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdAt,
            @RequestBody UpdateCommentRequest updateCommentRequest) {

        try {
            String result = commentService.updateComment(updateCommentRequest, testOrderId, createdAt);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Log error and return a proper response
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to update comment: " + e.getMessage());
        }
    }
}

