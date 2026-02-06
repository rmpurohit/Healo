package com.healo.module.report.dto;

import com.healo.module.report.entity.LabPatientAccess;
import com.healo.module.report.entity.LabReport;
import com.healo.module.report.entity.ReportPermission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ReportDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabReportResponse {
        private UUID id;
        private UUID laboratoryId;
        private String laboratoryName;
        private UUID patientId;
        private String patientName;
        private String reportType;
        private String title;
        private String description;
        private String fileName;
        private String fileContentType;
        private Long fileSize;
        private LocalDateTime uploadedAt;

        public static LabReportResponse fromEntity(LabReport report) {
            return LabReportResponse.builder()
                    .id(report.getId())
                    .laboratoryId(report.getLaboratory().getId())
                    .laboratoryName(report.getLaboratory().getName())
                    .patientId(report.getPatient().getId())
                    .patientName(report.getPatient().getFullName())
                    .reportType(report.getReportType())
                    .title(report.getTitle())
                    .description(report.getDescription())
                    .fileName(report.getFileName())
                    .fileContentType(report.getFileContentType())
                    .fileSize(report.getFileSize())
                    .uploadedAt(report.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UploadReportRequest {
        @NotNull(message = "Patient ID is required")
        private UUID patientId;

        @NotBlank(message = "Report type is required")
        private String reportType;

        @NotBlank(message = "Title is required")
        private String title;

        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportPermissionResponse {
        private UUID id;
        private UUID reportId;
        private String reportTitle;
        private UUID doctorId;
        private String doctorName;
        private LocalDateTime grantedAt;

        public static ReportPermissionResponse fromEntity(ReportPermission permission) {
            return ReportPermissionResponse.builder()
                    .id(permission.getId())
                    .reportId(permission.getReport().getId())
                    .reportTitle(permission.getReport().getTitle())
                    .doctorId(permission.getDoctor().getId())
                    .doctorName(permission.getDoctor().getFullName())
                    .grantedAt(permission.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GrantPermissionRequest {
        @NotNull(message = "Doctor ID is required")
        private UUID doctorId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabPatientAccessResponse {
        private UUID id;
        private UUID laboratoryId;
        private String laboratoryName;
        private UUID patientId;
        private String patientName;
        private boolean uploadAllowed;
        private LocalDateTime grantedAt;

        public static LabPatientAccessResponse fromEntity(LabPatientAccess access) {
            return LabPatientAccessResponse.builder()
                    .id(access.getId())
                    .laboratoryId(access.getLaboratory().getId())
                    .laboratoryName(access.getLaboratory().getName())
                    .patientId(access.getPatient().getId())
                    .patientName(access.getPatient().getFullName())
                    .uploadAllowed(access.isUploadAllowed())
                    .grantedAt(access.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GrantLabAccessRequest {
        @NotNull(message = "Laboratory ID is required")
        private UUID laboratoryId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportWithPermissionsResponse {
        private LabReportResponse report;
        private List<ReportPermissionResponse> permissions;
    }
}
