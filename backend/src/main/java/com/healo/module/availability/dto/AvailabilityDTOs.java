package com.healo.module.availability.dto;

import com.healo.module.availability.entity.DoctorAvailability;
import com.healo.module.availability.entity.DoctorBreak;
import com.healo.module.availability.entity.DoctorSchedule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class AvailabilityDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailabilitySlotResponse {
        private UUID id;
        private DayOfWeek dayOfWeek;
        private String dayName;
        private LocalTime startTime;
        private LocalTime endTime;

        public static AvailabilitySlotResponse fromEntity(DoctorAvailability availability) {
            return AvailabilitySlotResponse.builder()
                    .id(availability.getId())
                    .dayOfWeek(availability.getDayOfWeek())
                    .dayName(availability.getDayOfWeek().toString())
                    .startTime(availability.getStartTime())
                    .endTime(availability.getEndTime())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreakSlotResponse {
        private UUID id;
        private DayOfWeek dayOfWeek;
        private String dayName;
        private LocalTime startTime;
        private LocalTime endTime;

        public static BreakSlotResponse fromEntity(DoctorBreak breakSlot) {
            return BreakSlotResponse.builder()
                    .id(breakSlot.getId())
                    .dayOfWeek(breakSlot.getDayOfWeek())
                    .dayName(breakSlot.getDayOfWeek().toString())
                    .startTime(breakSlot.getStartTime())
                    .endTime(breakSlot.getEndTime())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DoctorScheduleResponse {
        private UUID doctorId;
        private String doctorName;
        private List<AvailabilitySlotResponse> availabilitySlots;
        private List<BreakSlotResponse> breakSlots;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateAvailabilityRequest {
        @NotNull(message = "Day of week is required")
        private DayOfWeek dayOfWeek;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "End time is required")
        private LocalTime endTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateBreakRequest {
        @NotNull(message = "Day of week is required")
        private DayOfWeek dayOfWeek;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "End time is required")
        private LocalTime endTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SetScheduleRequest {
        @Valid
        private List<CreateAvailabilityRequest> availabilitySlots;

        @Valid
        private List<CreateBreakRequest> breakSlots;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSlot {
        private LocalTime startTime;
        private LocalTime endTime;
        private boolean available;
        private UUID existingAppointmentId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayAvailability {
        private LocalDate date;
        private DayOfWeek dayOfWeek;
        private String dayName;
        private List<TimeSlot> slots;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarResponse {
        private UUID doctorId;
        private String doctorName;
        private LocalDate startDate;
        private LocalDate endDate;
        private List<DayAvailability> days;
    }

    // ==================== Simplified Schedule DTOs ====================

    /**
     * Request to set a simplified schedule for a single day.
     * Weekends (SATURDAY, SUNDAY) are not allowed.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SetSimplifiedScheduleRequest {
        @NotNull(message = "Day of week is required")
        private DayOfWeek dayOfWeek;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "Shift length is required")
        @Min(value = 8, message = "Shift length must be 8 or 10 hours")
        @Max(value = 10, message = "Shift length must be 8 or 10 hours")
        private Integer shiftLengthHours;
    }

    /**
     * Request to set the full weekly schedule.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SetWeeklyScheduleRequest {
        @Valid
        private List<SetSimplifiedScheduleRequest> schedules;
    }

    /**
     * Response with calculated schedule fields.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScheduleEntryResponse {
        private UUID id;
        private DayOfWeek dayOfWeek;
        private String dayName;
        private LocalTime startTime;
        private LocalTime endTime;
        private int shiftLengthHours;
        private LocalTime breakStartTime;
        private LocalTime breakEndTime;
        private int breakDurationMinutes;
        private LocalDate effectiveFrom;
        private boolean active;

        public static ScheduleEntryResponse fromEntity(DoctorSchedule schedule) {
            return ScheduleEntryResponse.builder()
                    .id(schedule.getId())
                    .dayOfWeek(schedule.getDayOfWeek())
                    .dayName(schedule.getDayOfWeek().toString())
                    .startTime(schedule.getStartTime())
                    .endTime(schedule.getEndTime())
                    .shiftLengthHours(schedule.getShiftLengthHours())
                    .breakStartTime(schedule.getBreakStartTime())
                    .breakEndTime(schedule.getBreakEndTime())
                    .breakDurationMinutes(schedule.getBreakDurationMinutes())
                    .effectiveFrom(schedule.getEffectiveFrom())
                    .active(schedule.isActive())
                    .build();
        }
    }

    /**
     * Response for the complete simplified schedule.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SimplifiedScheduleResponse {
        private UUID doctorId;
        private String doctorName;
        private DayOfWeek dayOff;
        private List<ScheduleEntryResponse> schedules;
        private LocalDate effectiveFrom;
    }
}
