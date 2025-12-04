package com.team4.patientservice.service;

import com.team4.patientservice.dto.request.CreateCommentRequest;
import com.team4.patientservice.dto.request.UpdateCommentRequest;
import com.team4.patientservice.dto.response.CommentByTest;
import com.team4.patientservice.dto.response.CommentByUser;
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
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final TestOrderRepository testOrderRepository;
    private final getUserByIAM getUserByIAM;

    public List<CommentByTest> getCommentByTestId(long testId){
        List<Comment> allcomment =commentRepository.findByTestOrder_TestOrderId(testId);
        List<CommentByTest> showcomment = new ArrayList<>();

        for (Comment comment : allcomment) {
            CommentByTest cm = new CommentByTest();
            cm.setCreateAt(comment.getCreateAt());
            cm.setMessage(comment.getMessage());
            cm.setRate(comment.getRate());;
            cm.setUserId(comment.getUserId());
          showcomment.add(cm);
        }

        return showcomment;
    }
    public List<CommentByUser> getCommentByUserId(long userId){
        List<Comment> comment = commentRepository.findByUserId(userId);
        List<CommentByUser> cmuList = new ArrayList<>();
        for(Comment cm :comment){
            CommentByUser cmu = new CommentByUser();
            cmu.setMessage(cm.getMessage());
            cmu.setTestId(cm.getTestOrder().getTestOrderId());
            cmu.setCreateAt(cm.getCreateAt());
            cmu.setRate(cm.getRate());
            cmuList.add(cmu);
        }
        return cmuList;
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

    public void deleteComment(long testOrderId, LocalDateTime createdAt) {
        CommentId id = new CommentId((Long) testOrderId, createdAt);
        commentRepository.deleteById(id);
    }
    
    public String updateComment(UpdateCommentRequest updateCommentRequest, Long testOrderId, LocalDateTime createdAt) {
        try {
            Comment comment = commentRepository.findByTestOrder_TestOrderIdAndCreateAt(testOrderId, createdAt);
            if(comment != null){
                comment.setMessage(updateCommentRequest.getMessage());
                comment.setRate(updateCommentRequest.getRate());
                commentRepository.save(comment);
                return "Update Successfully";
            } else {
                return "Comment not found";
            }
        } catch (Exception e) {
            // Handle the exception
            System.err.println("Error occurred while updating comment: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to update comment: " + e.getMessage(), e);
        }
    }
}
