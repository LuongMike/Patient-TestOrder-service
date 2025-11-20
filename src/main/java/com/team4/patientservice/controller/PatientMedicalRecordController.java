package com.team4.patientservice.controller;

import com.team4.patientservice.dto.DocDTO;
import com.team4.patientservice.dto.PatientInfoDTO;
import com.team4.patientservice.dto.PatientMedicalRecordDetailDTO;
import com.team4.patientservice.dto.PatientMedicalRecordUpdateRequest;
import com.team4.patientservice.dto.PatientRecordListDTO;
import com.team4.patientservice.model.PatientMedicalRecord;
import com.team4.patientservice.service.PatientMedicalRecordService;
import com.team4.patientservice.token.TokenContextHolder;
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
@RequestMapping("/api/patient-records")
@RequiredArgsConstructor
public class PatientMedicalRecordController {

    private final PatientMedicalRecordService recordService;
    private final PatientMedicalRecordService patientMedicalRecordService;

    private final
    /**
     * 3.4.1.4 View All Patient Medical Records
     * API này đáp ứng tất cả các yêu cầu: paginated, search, filter.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'SUPERVISOR')")
    ResponseEntity<Page<PatientRecordListDTO>> getAllPatientMedicalRecords(
            @PageableDefault(size = 20, sort = "recordDate") Pageable pageable,

            @RequestParam(required = false) String search,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate,

            @RequestParam(required = false) String testType,

            @RequestParam(required = false) String instrument,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Page<PatientRecordListDTO> results = recordService.viewAllRecords(
                pageable, search, visitDate, testType, instrument, startDate, endDate
        );

        return ResponseEntity.ok(results);
    }

    @GetMapping("/{recordId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'SUPERVISOR')")
    public ResponseEntity<PatientMedicalRecordDetailDTO> getPatientMedicalRecordById(@PathVariable Long recordId) {
        PatientMedicalRecordDetailDTO recordDetailDTO = recordService.getRecordById(recordId);
        return ResponseEntity.ok(recordDetailDTO);
    }

    @PatchMapping("/{recordId}")
    public ResponseEntity<PatientMedicalRecord> updateRecord(
            @PathVariable Long recordId,
            @RequestBody PatientMedicalRecordUpdateRequest request) {

        PatientMedicalRecord updated = recordService.updateRecord(recordId, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRecord(
            @PathVariable Long recordId,
            @RequestParam(defaultValue = "false") boolean confirm,
            @RequestParam(defaultValue = "true") boolean softDelete) {

        if (!confirm) {
            return ResponseEntity.badRequest().body("Deletion not confirmed. Please confirm irreversible action.");
        }

        try {
            recordService.deleteRecord(recordId, softDelete);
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