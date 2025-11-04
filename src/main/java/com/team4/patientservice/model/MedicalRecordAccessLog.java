package com.team4.patientservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "medical_record_access_log")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordAccessLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime accessedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionType actionType;

    @Column(nullable = false)
    private Long accessedBy; //AccessedBy (UserID to IAM Service)

    // Quan hệ N-1: Nhiều Log thuộc về một Record
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false) // Đây là RecordID (FK)
    private PatientMedicalRecord patientMedicalRecord;
}