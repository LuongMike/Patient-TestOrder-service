package com.team4.patientservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "test_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "test_order_id")
    private Long testOrderId;

    @Column
    private String testType;

    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    @Column(nullable = false)
    private String status; //PENDING, COMPLETED, REVIEWED

    @Column
    private Long doctorId; // DoctorID (FK) - Lưu ID từ IAM Service

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdOn; //Date create test order

    private LocalDateTime runOn; //Date run

    // Quan hệ N-1: Nhiều Record thuộc về một Patient
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false) // Đây là PatientID (FK)
    private Patient patient;

    // Quan hệ 1-N: Một đơn có nhiều kết quả chi tiết (để mở rộng sau này)
    @OneToMany(mappedBy = "testOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestResult> testResults;
}