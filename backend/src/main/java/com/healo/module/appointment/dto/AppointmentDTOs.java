package com.healo.module.appointment.dto;

import com.healo.module.appointment.entity.Appointment;
import com.healo.module.appointment.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

public class AppointmentDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppointmentResponse {
        private UUID id;
        private UUID doctorId;
        private String doctorName;
        private String doctorSpecialty;
        private UUID patientId;
        private String patientName;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private AppointmentStatus status;
        private String reason;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime confirmedAt;

        public static AppointmentResponse fromEntity(Appointment appointment) {
            return AppointmentResponse.builder()
                    .id(appointment.getId())
                    .doctorId(appointment.getDoctor().getId())
                    .doctorName(appointment.getDoctor().getFullName())
                    .doctorSpecialty(appointment.getDoctor().getSpecialty().getDisplayName())
                    .patientId(appointment.getPatient().getId())
                    .patientName(appointment.getPatient().getFullName())
                    .startTime(appointment.getStartTime())
                    .endTime(appointment.getEndTime())
                    .status(appointment.getStatus())
                    .reason(appointment.getReason())
                    .notes(appointment.getNotes())
                    .createdAt(appointment.getCreatedAt())
                    .confirmedAt(appointment.getConfirmedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateAppointmentRequest {
        @NotNull(message = "Doctor ID is required")
        private UUID doctorId;

        @NotNull(message = "Start time is required")
        private LocalDateTime startTime;

        private String reason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateAppointmentRequest {
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CancelAppointmentRequest {
        private String cancellationReason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppointmentStatsResponse {
        private long totalAppointments;
        private long pendingAppointments;
        private long confirmedAppointments;
        private long completedAppointments;
        private long cancelledAppointments;
    }
}
