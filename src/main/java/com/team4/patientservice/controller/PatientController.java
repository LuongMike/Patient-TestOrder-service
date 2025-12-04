package com.team4.patientservice.controller;

import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientInfoDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.dto.request.CreatePatientRequest;
import com.team4.patientservice.dto.request.PatientUpdateRequest;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // API 1: View all list patients (Admin/Doctor/Supervisor)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<Page<PatientRecordListDTO>> getAllPatients(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String testType,
            @RequestParam(required = false) String machineName,
            // Sử dụng @DateTimeFormat để parse chuỗi ngày giờ từ URL (ISO format: yyyy-MM-dd'T'HH:mm:ss)
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate
    ){

        return ResponseEntity.ok(patientService.viewAllPatients(pageable, search, testType, machineName, fromDate, toDate));
    }

    // API 2: View detail a patient (Admin/Doctor/Supervisor)
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN', 'PATIENT')")
    public ResponseEntity<PatientDetailDTO> getPatientDetail(@PathVariable Long id){
        return ResponseEntity.ok(patientService.getPatientDetail(id));
    }


    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<Patient> updatePatient(
            @PathVariable Long id,
            @RequestBody PatientUpdateRequest request
    ) {
        return ResponseEntity.ok(patientService.updatePatient(id, request));
    }

    // API 3: Delete patient medical record (Admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deletePatient(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean confirm,
            @RequestParam(defaultValue = "true") boolean softDelete) {

        if (!confirm) {
            return ResponseEntity.badRequest().body("Deletion not confirmed. Please confirm irreversible action.");
        }

        try {
            patientService.deletePatient(id, softDelete);
            return ResponseEntity.ok("Patient medical record deleted successfully.");
        } catch (jakarta.persistence.EntityNotFoundException e){
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e){
            return ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e){
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete patient medical record.");
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR')")
    public ResponseEntity<PatientInfoDTO> createPatient(@RequestBody CreatePatientRequest request) {
        // Gọi service đã có logic Saga/Rollback
        PatientInfoDTO newPatient = patientService.createPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(newPatient);
    }
}