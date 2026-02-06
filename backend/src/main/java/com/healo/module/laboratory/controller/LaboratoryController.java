package com.healo.module.laboratory.controller;

import com.healo.common.dto.ApiResponse;
import com.healo.common.dto.PageResponse;
import com.healo.module.laboratory.dto.LaboratoryDTOs.*;
import com.healo.module.laboratory.service.LaboratoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/laboratories")
@RequiredArgsConstructor
@Tag(name = "Laboratories", description = "Laboratory management endpoints")
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    @GetMapping
    @Operation(summary = "Get all active laboratories")
    public ResponseEntity<ApiResponse<PageResponse<LaboratoryResponse>>> getAllLaboratories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("name"));
        var laboratories = laboratoryService.getAllLaboratories(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(laboratories)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get laboratory by ID")
    public ResponseEntity<ApiResponse<LaboratoryResponse>> getLaboratoryById(@PathVariable UUID id) {
        var laboratory = laboratoryService.getLaboratoryById(id);
        return ResponseEntity.ok(ApiResponse.success(laboratory));
    }

    @GetMapping("/profile/{userId}")
    @PreAuthorize("hasRole('LABORATORY')")
    @Operation(summary = "Get laboratory profile by user ID")
    public ResponseEntity<ApiResponse<LaboratoryProfileResponse>> getLaboratoryProfile(@PathVariable UUID userId) {
        var profile = laboratoryService.getLaboratoryProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile/{userId}")
    @PreAuthorize("hasRole('LABORATORY')")
    @Operation(summary = "Update laboratory profile")
    public ResponseEntity<ApiResponse<LaboratoryProfileResponse>> updateLaboratoryProfile(
            @PathVariable UUID userId,
            @RequestBody UpdateLaboratoryProfileRequest request) {
        var profile = laboratoryService.updateLaboratoryProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(profile, "Profile updated successfully"));
    }
}
