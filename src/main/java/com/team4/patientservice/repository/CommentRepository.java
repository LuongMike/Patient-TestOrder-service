package com.team4.patientservice.repository;

import com.team4.patientservice.model.Comment;
import com.team4.patientservice.model.CommentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, CommentId> {

    // Custom query methods

    // Find all comments for a given TestOrder
    List<Comment> findByTestOrder_TestOrderId(Long testOrderId);
    // Optional: find comments by composite key parts
    List<Comment> findByUserId(Long userId);
    Comment findByTestOrder_TestOrderIdAndCreateAt(Long testOrderId, java.time.LocalDateTime createAt);
}
