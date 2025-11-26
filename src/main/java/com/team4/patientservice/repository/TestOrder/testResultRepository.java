package com.team4.patientservice.repository.TestOrder;

import com.team4.patientservice.model.TestOrderEntity.TestOrder;
import com.team4.patientservice.model.TestOrderEntity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface testResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByTestOrder(TestOrder order);
}
