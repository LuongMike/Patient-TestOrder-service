package com.team4.patientservice.repository;

import com.team4.patientservice.model.FlaggingSet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlaggingSetRepository extends JpaRepository<FlaggingSet, Long> {
}
