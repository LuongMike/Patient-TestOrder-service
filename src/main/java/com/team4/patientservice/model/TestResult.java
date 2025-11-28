package com.team4.patientservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "value_numeric")
    Double valueNumeric;

    @Column(name = "value_string")
    String valueString;

    private String unit;

    @Column(name = "min_ref_value")
    private Double minRefValue;

    @Column(name = "max_ref_value")
    private Double maxRefValue;

    @Column(name = "ref_range_display")
    private String refRangeDisplay;

    @Column(name = "flag_code")
    private String flagCode;

    @Column(name = "is_abnormal")
    private Boolean isAbnormal;

    @Column(name = "is_manually_updated")
    private Boolean isManuallyUpdated;

    private Boolean isActive;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "batch")
    private String batch;

    @Column(name = "lot_number")
    private String lotNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_order_id")
    private TestOrder testOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flagging_set_id")
    private FlaggingSet flaggingSet;
}
