package com.team4.patientservice.model;


import com.team4.patientservice.model.OrderStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "test_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long testOrderId;

    @Column(name = "creator_user_id")
    Long creatorUserId;

    @Column(name = "conductor_user_id")
    Long conductorUserId;

    @Column(name = "reviewer_user_id")
    Long reviewerUserId;

    @Column(columnDefinition = "TEXT")
    String notes;
    Boolean isActive;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    OrderStatus status;

    LocalDateTime createdAt;
    LocalDateTime updatedAt;

    @Column(name = "sample_id", unique = true, length = 50)
    private String sampleId; // Mã Barcode dán trên ống nghiệm

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    Patient patient;

    @OneToMany(mappedBy = "testOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<TestResult> testResults;
    @OneToMany(mappedBy = "testOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;

}
