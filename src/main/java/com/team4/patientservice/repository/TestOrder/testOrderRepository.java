package com.team4.patientservice.repository.TestOrder;

import com.team4.patientservice.model.TestOrderEntity.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface testOrderRepository extends JpaRepository<TestOrder, Long> {
    TestOrder findByPatientId(Long patientId);
}
