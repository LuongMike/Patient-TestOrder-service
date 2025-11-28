package com.team4.patientservice.controller;

import com.team4.patientservice.model.Comment;
import com.team4.patientservice.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    @GetMapping("/{testId}")
    public List<Comment> getCommentsByTestId (@PathVariable long testId){
        return commentService.getCommentByTestId(testId);
    }
    @GetMapping("/{userId}")
    public List<Comment> getCommentByUserId(long userId){
        return  commentService.getCommentByUserId(userId);
    }
    @DeleteMapping("/{testId}/{createAt}")
 public String deleteComment(@PathVariable long testId, @PathVariable LocalDateTime createAt){
         commentService.deleteComment(testId,createAt);
        return "Delete Successfully";

 }
 @PostMapping("/create")
 public Comment createComment(Comment comment){

 }
}
