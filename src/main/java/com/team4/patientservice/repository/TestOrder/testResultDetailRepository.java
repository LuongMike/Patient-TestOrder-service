package com.team4.patientservice.repository.TestOrder;

import com.team4.patientservice.model.TestOrderEntity.TestResultDetail;
import org.springframework.data.jpa.repository.JpaRepository;


public interface testResultDetailRepository extends JpaRepository<TestResultDetail, Long> {
}
