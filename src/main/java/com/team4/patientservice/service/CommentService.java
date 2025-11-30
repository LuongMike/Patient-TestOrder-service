package com.team4.patientservice.service;

import com.team4.patientservice.dto.request.CreateCommentRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.model.Comment;
import com.team4.patientservice.model.CommentId;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.repository.CommentRepository;
import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.utils.getUserByIAM;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TestOrderRepository testOrderRepository;
    private final getUserByIAM getUserByIAM;

    public List<Comment> getCommentByTestId(long testId){
        List<Comment> allcomment =commentRepository.findByTestOrder_TestOrderId(testId);


        for (Comment comment : allcomment) {
            System.out.println(comment.getUserId() + " - " + comment.getMessage());
        }

        return commentRepository.findByTestOrder_TestOrderId(testId);
    }
    public List<Comment> getCommentByUserId(long userId){
        return commentRepository.findByUserId(userId);
    }

    public Comment createComment(CreateCommentRequest createCommentRequest) {
        TestOrder testOrder = testOrderRepository.findById(createCommentRequest.getTestOrderId())
                .orElseThrow(() -> new RuntimeException("TestOrder not found"));
        UserResponse user = getUserByIAM.getUserByToken();
        
        Comment comment = new Comment();
        comment.setTestOrder(testOrder);
        comment.setUserId(user.getId());
        comment.setMessage(createCommentRequest.getMessage());
        comment.setRate(createCommentRequest.getRate());
        comment.setCreateAt(LocalDateTime.now());

        return commentRepository.save(comment);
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
