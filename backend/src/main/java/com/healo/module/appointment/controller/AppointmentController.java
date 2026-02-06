package com.healo.module.appointment.controller;

import com.healo.common.dto.ApiResponse;
import com.healo.common.dto.PageResponse;
import com.healo.module.appointment.dto.AppointmentDTOs.*;
import com.healo.module.appointment.entity.AppointmentStatus;
import com.healo.module.appointment.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Appointment management endpoints")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Create a new appointment request")
    public ResponseEntity<ApiResponse<AppointmentResponse>> createAppointment(
            @PathVariable UUID patientUserId,
            @Valid @RequestBody CreateAppointmentRequest request) {
        var appointment = appointmentService.createAppointment(patientUserId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(appointment, "Appointment request sent successfully"));
    }

    @GetMapping("/{appointmentId}")
    @Operation(summary = "Get appointment by ID")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointment(@PathVariable UUID appointmentId) {
        var appointment = appointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(appointment));
    }

    @PatchMapping("/{appointmentId}/confirm/{doctorUserId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Confirm an appointment (doctor only)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirmAppointment(
            @PathVariable UUID appointmentId,
            @PathVariable UUID doctorUserId) {
        var appointment = appointmentService.confirmAppointment(doctorUserId, appointmentId);
        return ResponseEntity.ok(ApiResponse.success(appointment, "Appointment confirmed"));
    }

    @PatchMapping("/{appointmentId}/cancel/{userId}")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable UUID appointmentId,
            @PathVariable UUID userId,
            @RequestBody(required = false) CancelAppointmentRequest request) {
        if (request == null) {
            request = new CancelAppointmentRequest();
        }
        var appointment = appointmentService.cancelAppointment(userId, appointmentId, request);
        return ResponseEntity.ok(ApiResponse.success(appointment, "Appointment cancelled"));
    }

    @PatchMapping("/{appointmentId}/complete/{doctorUserId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mark appointment as completed (doctor only)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> completeAppointment(
            @PathVariable UUID appointmentId,
            @PathVariable UUID doctorUserId,
            @RequestBody(required = false) UpdateAppointmentRequest request) {
        var appointment = appointmentService.completeAppointment(doctorUserId, appointmentId, request);
        return ResponseEntity.ok(ApiResponse.success(appointment, "Appointment completed"));
    }

    @GetMapping("/doctor/{doctorUserId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor's appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getDoctorAppointments(
            @PathVariable UUID doctorUserId,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startTime"));
        var appointments = appointmentService.getDoctorAppointments(doctorUserId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(appointments)));
    }

    @GetMapping("/doctor/{doctorUserId}/upcoming")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor's upcoming appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getUpcomingDoctorAppointments(
            @PathVariable UUID doctorUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size);
        var appointments = appointmentService.getUpcomingDoctorAppointments(doctorUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(appointments)));
    }

    @GetMapping("/patient/{patientUserId}")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get patient's appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getPatientAppointments(
            @PathVariable UUID patientUserId,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startTime"));
        var appointments = appointmentService.getPatientAppointments(patientUserId, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(appointments)));
    }

    @GetMapping("/patient/{patientUserId}/upcoming")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get patient's upcoming appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getUpcomingPatientAppointments(
            @PathVariable UUID patientUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size);
        var appointments = appointmentService.getUpcomingPatientAppointments(patientUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(appointments)));
    }
}
