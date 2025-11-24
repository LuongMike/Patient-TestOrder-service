package com.team4.patientservice.controller;

import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.dto.request.PatientUpdateRequest;
import com.team4.patientservice.model.Patient;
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


    @PatchMapping("/{id}")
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


//    @PatchMapping("/{recordId}")
//    public ResponseEntity<PatientMedicalRecord> updateRecord(
//            @PathVariable Long recordId,
//            @RequestBody PatientMedicalRecordUpdateRequest request) {
//
//        @PostMapping
//        public PatientInfoDTO createPatient(@RequestBody CreatePatientRequest request) {
//            return recordService.createPatient(request);
//        }
//
//        @DeleteMapping("/{recordId}")
//        @PreAuthorize("hasRole('ADMIN')")
//        public ResponseEntity<?> deleteRecord(
//                @PathVariable Long recordId,
//        @RequestParam(defaultValue = "false") boolean confirm,
//        @RequestParam(defaultValue = "true") boolean softDelete) {
//
//            if (!confirm) {
//                return ResponseEntity.badRequest().body("Deletion not confirmed. Please confirm irreversible action.");
//            }
//
//            try {
//                recordService.deleteRecord(recordId, softDelete);
//                return ResponseEntity.ok("Patient medical record deleted successfully.");
//            } catch (jakarta.persistence.EntityNotFoundException e){
//                return ResponseEntity.notFound().build();
//            } catch (IllegalStateException e){
//                return ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT).body(e.getMessage());
//            } catch (Exception e){
//                return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete patient medical record.");
//            }
//        }


    }