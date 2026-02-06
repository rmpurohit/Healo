package com.healo.module.report.controller;

import com.healo.common.dto.ApiResponse;
import com.healo.common.dto.PageResponse;
import com.healo.module.report.dto.ReportDTOs.*;
import com.healo.module.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Lab report management endpoints")
public class ReportController {

    private final ReportService reportService;

    @PostMapping(value = "/upload/{labUserId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('LABORATORY')")
    @Operation(summary = "Upload a new lab report")
    public ResponseEntity<ApiResponse<LabReportResponse>> uploadReport(
            @PathVariable UUID labUserId,
            @RequestPart("request") @Valid UploadReportRequest request,
            @RequestPart("file") MultipartFile file) {
        var report = reportService.uploadReport(labUserId, request, file);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(report, "Report uploaded successfully"));
    }

    @GetMapping("/{reportId}")
    @Operation(summary = "Get report by ID")
    public ResponseEntity<ApiResponse<LabReportResponse>> getReport(
            @PathVariable UUID reportId,
            @RequestParam UUID userId,
            @RequestParam String role) {
        var report = reportService.getReportById(reportId, userId, role);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/patient/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get patient's reports")
    public ResponseEntity<ApiResponse<PageResponse<LabReportResponse>>> getPatientReports(
            @PathVariable UUID patientUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var reports = reportService.getPatientReports(patientUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(reports)));
    }

    @GetMapping("/laboratory/{labUserId}")
    @PreAuthorize("hasRole('LABORATORY')")
    @Operation(summary = "Get laboratory's reports")
    public ResponseEntity<ApiResponse<PageResponse<LabReportResponse>>> getLaboratoryReports(
            @PathVariable UUID labUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var reports = reportService.getLaboratoryReports(labUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(reports)));
    }

    // Report permissions
    @PostMapping("/{reportId}/permissions/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Grant doctor access to a report")
    public ResponseEntity<ApiResponse<ReportPermissionResponse>> grantPermission(
            @PathVariable UUID reportId,
            @PathVariable UUID patientUserId,
            @Valid @RequestBody GrantPermissionRequest request) {
        var permission = reportService.grantReportPermission(patientUserId, reportId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(permission, "Permission granted"));
    }

    @DeleteMapping("/{reportId}/permissions/{patientUserId}/{doctorId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Revoke doctor access to a report")
    public ResponseEntity<ApiResponse<Void>> revokePermission(
            @PathVariable UUID reportId,
            @PathVariable UUID patientUserId,
            @PathVariable UUID doctorId) {
        reportService.revokeReportPermission(patientUserId, reportId, doctorId);
        return ResponseEntity.ok(ApiResponse.success(null, "Permission revoked"));
    }

    @GetMapping("/{reportId}/permissions/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get permissions for a report")
    public ResponseEntity<ApiResponse<List<ReportPermissionResponse>>> getPermissions(
            @PathVariable UUID reportId,
            @PathVariable UUID patientUserId) {
        var permissions = reportService.getReportPermissions(patientUserId, reportId);
        return ResponseEntity.ok(ApiResponse.success(permissions));
    }

    // Lab-Patient access
    @PostMapping("/lab-access/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Grant a laboratory access to upload reports")
    public ResponseEntity<ApiResponse<LabPatientAccessResponse>> grantLabAccess(
            @PathVariable UUID patientUserId,
            @Valid @RequestBody GrantLabAccessRequest request) {
        var access = reportService.grantLabAccess(patientUserId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(access, "Lab access granted"));
    }

    @DeleteMapping("/lab-access/{patientUserId}/{laboratoryId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Revoke laboratory access")
    public ResponseEntity<ApiResponse<Void>> revokeLabAccess(
            @PathVariable UUID patientUserId,
            @PathVariable UUID laboratoryId) {
        reportService.revokeLabAccess(patientUserId, laboratoryId);
        return ResponseEntity.ok(ApiResponse.success(null, "Lab access revoked"));
    }

    @GetMapping("/lab-access/patient/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get patient's lab access list")
    public ResponseEntity<ApiResponse<PageResponse<LabPatientAccessResponse>>> getPatientLabAccess(
            @PathVariable UUID patientUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size);
        var access = reportService.getPatientLabAccess(patientUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(access)));
    }

    @GetMapping("/lab-access/laboratory/{labUserId}")
    @PreAuthorize("hasRole('LABORATORY')")
    @Operation(summary = "Get laboratory's patients list")
    public ResponseEntity<ApiResponse<PageResponse<LabPatientAccessResponse>>> getLaboratoryPatients(
            @PathVariable UUID labUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size);
        var patients = reportService.getLaboratoryPatients(labUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(patients)));
    }
}
