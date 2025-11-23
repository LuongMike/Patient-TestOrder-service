package com.team4.patientservice.controller;

import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // API 1: View all list patients (Admin/Doctor/Supervisor)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'SUPERVISOR')")
    public ResponseEntity<Page<PatientRecordListDTO>> getAllPatients(
       @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
       @RequestParam(required = false) String search){

        return ResponseEntity.ok(patientService.viewAllPatients(pageable,search));
    }

    // API 2: View detail a patient (Admin/Doctor/Supervisor)
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'SUPERVISOR')")
    public ResponseEntity<PatientDetailDTO> getPatientDetail(@PathVariable Long id){
        return ResponseEntity.ok(patientService.getPatientDetail(id));
    }

}