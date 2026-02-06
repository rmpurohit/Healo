package com.healo.module.availability.controller;

import com.healo.common.dto.ApiResponse;
import com.healo.module.availability.dto.AvailabilityDTOs.*;
import com.healo.module.availability.service.AvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
@Tag(name = "Availability", description = "Doctor availability and scheduling endpoints")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get doctor's weekly schedule")
    public ResponseEntity<ApiResponse<DoctorScheduleResponse>> getDoctorSchedule(@PathVariable UUID doctorId) {
        var schedule = availabilityService.getDoctorSchedule(doctorId);
        return ResponseEntity.ok(ApiResponse.success(schedule));
    }

    @GetMapping("/doctor/{doctorId}/calendar")
    @Operation(summary = "Get doctor's calendar with available slots")
    public ResponseEntity<ApiResponse<CalendarResponse>> getDoctorCalendar(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        var calendar = availabilityService.getDoctorCalendar(doctorId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(calendar));
    }

    @PutMapping("/schedule/{userId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Set complete weekly schedule (replaces existing)")
    public ResponseEntity<ApiResponse<DoctorScheduleResponse>> setSchedule(
            @PathVariable UUID userId,
            @Valid @RequestBody SetScheduleRequest request) {
        var schedule = availabilityService.setDoctorSchedule(userId, request);
        return ResponseEntity.ok(ApiResponse.success(schedule, "Schedule updated successfully"));
    }

    @PostMapping("/slots/{userId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add a single availability slot")
    public ResponseEntity<ApiResponse<AvailabilitySlotResponse>> addAvailabilitySlot(
            @PathVariable UUID userId,
            @Valid @RequestBody CreateAvailabilityRequest request) {
        var slot = availabilityService.addAvailabilitySlot(userId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(slot, "Availability slot added"));
    }

    @PostMapping("/breaks/{userId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add a break slot")
    public ResponseEntity<ApiResponse<BreakSlotResponse>> addBreakSlot(
            @PathVariable UUID userId,
            @Valid @RequestBody CreateBreakRequest request) {
        var slot = availabilityService.addBreakSlot(userId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(slot, "Break slot added"));
    }

    @DeleteMapping("/slots/{userId}/{slotId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Delete an availability slot")
    public ResponseEntity<ApiResponse<Void>> deleteAvailabilitySlot(
            @PathVariable UUID userId,
            @PathVariable UUID slotId) {
        availabilityService.deleteAvailabilitySlot(userId, slotId);
        return ResponseEntity.ok(ApiResponse.success(null, "Availability slot deleted"));
    }

    @DeleteMapping("/breaks/{userId}/{slotId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Delete a break slot")
    public ResponseEntity<ApiResponse<Void>> deleteBreakSlot(
            @PathVariable UUID userId,
            @PathVariable UUID slotId) {
        availabilityService.deleteBreakSlot(userId, slotId);
        return ResponseEntity.ok(ApiResponse.success(null, "Break slot deleted"));
    }

    // ==================== Simplified Schedule Endpoints ====================

    @PutMapping("/schedule/simplified/{userId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Set simplified weekly schedule (changes effective from tomorrow)")
    public ResponseEntity<ApiResponse<SimplifiedScheduleResponse>> setSimplifiedSchedule(
            @PathVariable UUID userId,
            @Valid @RequestBody SetWeeklyScheduleRequest request) {
        var schedule = availabilityService.setSimplifiedSchedule(userId, request);
        return ResponseEntity.ok(ApiResponse.success(schedule, "Schedule updated. Changes will take effect from tomorrow."));
    }

    @GetMapping("/schedule/simplified/{doctorId}")
    @Operation(summary = "Get doctor's simplified schedule")
    public ResponseEntity<ApiResponse<SimplifiedScheduleResponse>> getSimplifiedSchedule(
            @PathVariable UUID doctorId) {
        var schedule = availabilityService.getSimplifiedSchedule(doctorId);
        return ResponseEntity.ok(ApiResponse.success(schedule));
    }
}
