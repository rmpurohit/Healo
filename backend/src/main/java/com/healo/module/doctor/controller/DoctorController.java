package com.healo.module.doctor.controller;

import com.healo.common.dto.ApiResponse;
import com.healo.common.dto.PageResponse;
import com.healo.module.doctor.dto.DoctorDTOs.*;
import com.healo.module.doctor.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Doctor management endpoints")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    @Operation(summary = "Get all doctors accepting patients")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> getAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastName") String sortBy) {
        var pageable = PageRequest.of(page, size, Sort.by(sortBy));
        var doctors = doctorService.getAllDoctors(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(doctors)));
    }

    @GetMapping("/specialty/{specialty}")
    @Operation(summary = "Get doctors by specialty")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> getDoctorsBySpecialty(
            @PathVariable String specialty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("lastName"));
        var doctors = doctorService.getDoctorsBySpecialty(specialty, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(doctors)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search doctors by name and/or specialty")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> searchDoctors(
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("lastName"));
        var doctors = doctorService.searchDoctors(specialty, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(doctors)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get doctor by ID")
    public ResponseEntity<ApiResponse<DoctorResponse>> getDoctorById(@PathVariable UUID id) {
        var doctor = doctorService.getDoctorById(id);
        return ResponseEntity.ok(ApiResponse.success(doctor));
    }

    @GetMapping("/specialties")
    @Operation(summary = "Get all medical specialties")
    public ResponseEntity<ApiResponse<List<SpecialtyResponse>>> getAllSpecialties() {
        var specialties = doctorService.getAllSpecialties();
        return ResponseEntity.ok(ApiResponse.success(specialties));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get current doctor's profile")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        // We need to get user ID from email - this will be handled via security context
        // For now, this is a placeholder that will be enhanced with proper security context
        return ResponseEntity.ok(ApiResponse.error("Use /api/doctors/profile/{userId} with your user ID"));
    }

    @GetMapping("/profile/{userId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor profile by user ID")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> getDoctorProfile(@PathVariable UUID userId) {
        var profile = doctorService.getDoctorProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile/{userId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update doctor profile")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> updateDoctorProfile(
            @PathVariable UUID userId,
            @RequestBody UpdateDoctorProfileRequest request) {
        var profile = doctorService.updateDoctorProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(profile, "Profile updated successfully"));
    }
}
