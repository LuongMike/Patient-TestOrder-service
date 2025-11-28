package com.team4.patientservice.service;

import com.team4.patientservice.model.Comment;
import com.team4.patientservice.model.CommentId;
import com.team4.patientservice.repository.CommentRepository;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Service
public class CommentService {
    private final CommentRepository commentRepository;

    public List<Comment> getCommentByTestId(long testId){
        return commentRepository.findByTestOrder_TestOrderId(testId);
    }
    public List<Comment> getCommentByUserId(long userId){
        return commentRepository.findByUserId(userId);
    }
    public void deleteComment(Long testOrderId, LocalDateTime createdAt) {
        CommentId id = new CommentId(testOrderId, createdAt);
        commentRepository.deleteById(id);
    }
    public Comment updateComment(Long testOrderId, LocalDateTime createdAt, String newMessage) {
        CommentId id = new CommentId(testOrderId, createdAt);

        return commentRepository.findById(id)
                .map(existing -> {
                    existing.setMessage(newMessage);
                    return commentRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Comment not found"));
    }
}
