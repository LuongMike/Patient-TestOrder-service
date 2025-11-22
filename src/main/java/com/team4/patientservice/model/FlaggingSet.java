package com.team4.patientservice.model;

import com.team4.patientservice.model.TestOrderEntity.TestResultDetail;
import com.team4.patientservice.model.enumEntity.DataType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Entity
@Table(name = "flagging_set")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlaggingSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long parameterId;

    String code;
    String name;
    String description;
    String unit;
    String testing_machine;

    Double rangeLowMale;
    Double rangeHighMale;
    Double rangeLowFemale;
    Double rangeHighFemale;

    Boolean isActive;

    @OneToMany(mappedBy = "flaggingSet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<TestResultDetail> testResultDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type")
    private DataType dataType;
}

