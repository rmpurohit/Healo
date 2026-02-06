package com.healo.module.patient.controller;

import com.healo.common.dto.ApiResponse;
import com.healo.module.patient.dto.PatientDTOs.*;
import com.healo.module.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "Patient management endpoints")
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'LABORATORY')")
    @Operation(summary = "Get patient by ID (for doctors/labs)")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatientById(@PathVariable UUID id) {
        var patient = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(patient));
    }

    @GetMapping("/profile/{userId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get patient profile by user ID")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatientProfile(@PathVariable UUID userId) {
        var profile = patientService.getPatientProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile/{userId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> updatePatientProfile(
            @PathVariable UUID userId,
            @RequestBody UpdatePatientProfileRequest request) {
        var profile = patientService.updatePatientProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(profile, "Profile updated successfully"));
    }
}
