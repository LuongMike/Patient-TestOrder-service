package com.team4.patientservice.controller;

import com.team4.patientservice.dto.PatientInfoDTO;
import com.team4.patientservice.dto.request.CreatePatientRequest;
import com.team4.patientservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/patients")
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;
    @PostMapping("/create")
    public PatientInfoDTO createPatient(@RequestBody CreatePatientRequest p){
        p.getUserRequest().setRoleName("PATIENT");
        return patientService.createPatient(p);
    }

}
