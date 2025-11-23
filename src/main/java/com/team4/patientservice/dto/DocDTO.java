package com.team4.patientservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocDTO {
    private Long id;
    private String fullname;
    private String email;
    private String phone_number;
}
