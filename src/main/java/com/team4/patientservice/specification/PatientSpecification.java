package com.team4.patientservice.specification;

import com.team4.patientservice.model.FlaggingSet;
import com.team4.patientservice.model.Patient;

import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.model.TestResult;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class PatientSpecification {
    // find by keywords (name, phone number, Email, or ID)
    public Specification<Patient> search(String keyword) {
        return (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            String likePattern = "%" + keyword.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), likePattern)
            );
        };
    }

    /**
     * Hàm filter nâng cao: Tìm bệnh nhân dựa trên thông tin xét nghiệm
     */
    public Specification<Patient> filterPatients(String testType, String machineName, LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, cb) -> {
            // Để tránh duplicate record khi join 1-N (1 bệnh nhân có nhiều test order), ta dùng distinct
            query.distinct(true);

            List<Predicate> predicates = new ArrayList<>();

            // Join bảng: Patient -> TestOrder
            Join<Patient, TestOrder> orders = root.join("testOrders", JoinType.LEFT);

            // 1. Filter theo ngày xét nghiệm (Date Range)
            if (fromDate != null && toDate != null) {
                predicates.add(cb.between(orders.get("createdAt"), fromDate, toDate));
            }

            // Nếu cần filter theo Máy hoặc Loại Test -> Cần Join sâu hơn: TestOrder -> TestResult -> FlaggingSet
            if ((testType != null && !testType.isEmpty()) || (machineName != null && !machineName.isEmpty())) {
                Join<TestOrder, TestResult> results = orders.join("testResults", JoinType.LEFT);
                Join<TestResult, FlaggingSet> flagging = results.join("flaggingSet", JoinType.LEFT);

                // 2. Filter theo Tên máy (Instrument used)
                if (machineName != null && !machineName.isEmpty()) {
                    predicates.add(cb.like(cb.lower(flagging.get("testing_machine")), "%" + machineName.toLowerCase() + "%"));
                }

                // 3. Filter theo Loại Test (Test Type / Code)
                if (testType != null && !testType.isEmpty()) {
                    predicates.add(cb.like(cb.lower(flagging.get("code")), "%" + testType.toLowerCase() + "%"));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
