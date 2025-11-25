package com.team4.patientservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "patient_medical_records")
@Getter
@Setter
public class PatientMedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @Column
    private LocalDateTime recordDate;

    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    @Column
    private String testType; // "filter the displayed list by test type"

    @Column
    private String instrumentUsed; // "filter... by the instrument used"

    @Column(columnDefinition = "TEXT")
    private String testResultsAndInterpretation;

    @Column
    private String reagentBatchLot;

    @Column(columnDefinition = "TEXT")
    private String errorsOrWarnings;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column
    private Long doctorId; // DoctorID (FK) - Lưu ID từ IAM Service

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean archived = false;

    @Column
    private LocalDateTime archivedAt;
    // Quan hệ N-1: Nhiều Record thuộc về một Patient
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false) // Đây là PatientID (FK)
    private Patient patient;

    // Quan hệ 1-N: Một Record "AccessedBy" nhiều Log
    @OneToMany(mappedBy = "patientMedicalRecord", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MedicalRecordAccessLog> accessLogs;
}