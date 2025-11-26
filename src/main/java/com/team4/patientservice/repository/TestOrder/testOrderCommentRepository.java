package com.team4.patientservice.repository.TestOrder;

import com.team4.patientservice.model.TestOrderEntity.TestOrderComment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface testOrderCommentRepository extends JpaRepository<TestOrderComment, Long> {
}
