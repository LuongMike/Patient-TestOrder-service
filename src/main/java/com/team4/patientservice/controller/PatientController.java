package com.team4.patientservice.controller;

import com.team4.patientservice.dto.PatientDetailDTO;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.dto.request.PatientUpdateRequest;
import com.team4.patientservice.model.Patient;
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
}
