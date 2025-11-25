package com.team4.patientservice.dto;

import com.team4.patientservice.model.Gender;
import com.team4.patientservice.model.Patient;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class PatientInfoDTO {
    private Long patientId;
    private String fullName;
    private LocalDateTime dateOfBirth;
    private String phoneNumber;
    private Gender gender;
    private String address;
    private String email;
    private Long userId;

    //them ten xet nghiem, progress(vi muon xoa thì progress phai done)



    public static PatientInfoDTO fromPatient(Patient patient){
        if (patient == null){
            return null;
        }
        return PatientInfoDTO.builder()
                .patientId(patient.getPatientId())
                .fullName(patient.getFullName())
                .dateOfBirth(patient.getDateOfBirth())
                .phoneNumber(patient.getPhoneNumber())
                .gender(patient.getGender())
                .address(patient.getAddress())

                .build();
    }
}
