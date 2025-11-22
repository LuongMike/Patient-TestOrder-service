package com.team4.patientservice.model.TestOrderEntity;

import com.team4.patientservice.model.FlaggingSet;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "test_result_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestResultDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "value_numeric")
    Double valueNumeric;

    @Column(name = "value_string")
    String valueString;

    @Column(name = "unit")
    String unit;

    @Column(name = "min_ref_value")
    Double minRefValue;

    @Column(name = "max_ref_value")
    Double maxRefValue;

    @Column(name = "ref_range_display")
    String refRangeDisplay;

    @Column(name = "flag_code")
    String flagCode;

    @Column(name = "is_abnormal")
    Boolean isAbnormal;

    @Column(name = "is_manually_updated")
    Boolean isManuallyUpdated;

    Boolean isActive;

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "updated_at")
    LocalDateTime updatedAt;

    @Column(name = "batch")
    String batch;

    @Column(name = "lot_number")
    String lotNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_result_id")
    TestResult testResult;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flagging_set_id")
    FlaggingSet flaggingSet;

    @OneToMany(mappedBy = "testResultDetail", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<TestOrderComment> comments;
}