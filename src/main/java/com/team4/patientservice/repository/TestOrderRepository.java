package com.team4.patientservice.repository;

import com.team4.patientservice.model.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {
    List<TestOrder> findByPatientId(Long patientId);

    List<TestOrder> findByTestOrderIdInAndIsActiveTrue(List<Long> ids);

    List<TestOrder> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    Optional<TestOrder> findBySampleId(String sampleId);
}
