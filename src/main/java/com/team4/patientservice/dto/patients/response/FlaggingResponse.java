package com.team4.patientservice.dto.patients.response;

import com.team4.patientservice.entity.enumEntity.DataType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlaggingResponse {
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
    DataType dataType;
}
