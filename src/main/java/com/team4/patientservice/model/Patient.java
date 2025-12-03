package com.team4.patientservice.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.team4.patientservice.utils.AttributeEncryptor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "patients")
@Getter
@Setter
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "patient_id")
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private LocalDateTime dateOfBirth;

    @Convert(converter = AttributeEncryptor.class)
    @Column(unique = true)
    private String phoneNumber;

    @Column(unique = true)
    private String email;

    private Long userId;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Convert(converter = AttributeEncryptor.class)
    @Column
    private String address;

    @Convert(converter = AttributeEncryptor.class)
    @Column(name = "identify_number", unique = true) // Thêm trường này nếu Entity cũ thiếu
    private String identifyNumber;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean archived = false;

    private LocalDateTime archivedAt;

    private Long archivedBy;

    // Rela 1-N: 1 Patient "Has" N TestOrder
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestOrder> testOrders;

    // Add relationship 1-N with Log
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<PatientAccessLog> accessLogs;
}