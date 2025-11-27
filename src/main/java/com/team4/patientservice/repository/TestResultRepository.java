package com.team4.patientservice.repository;

import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.model.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByTestOrder(TestOrder testOrder);
    List<TestResult> findByTestOrder_TestOrderId(Long testOrderId);
}
