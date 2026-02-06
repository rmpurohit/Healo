package com.healo.module.report.service;

import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.service.DoctorService;
import com.healo.module.laboratory.entity.Laboratory;
import com.healo.module.laboratory.service.LaboratoryService;
import com.healo.module.notification.service.NotificationService;
import com.healo.module.patient.entity.Patient;
import com.healo.module.patient.service.PatientService;
import com.healo.module.report.dto.ReportDTOs.*;
import com.healo.module.report.entity.LabPatientAccess;
import com.healo.module.report.entity.LabReport;
import com.healo.module.report.entity.ReportPermission;
import com.healo.module.report.repository.LabPatientAccessRepository;
import com.healo.module.report.repository.LabReportRepository;
import com.healo.module.report.repository.ReportPermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final LabReportRepository reportRepository;
    private final ReportPermissionRepository permissionRepository;
    private final LabPatientAccessRepository labPatientAccessRepository;
    private final LaboratoryService laboratoryService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final NotificationService notificationService;

    @Value("${app.upload.path:./uploads}")
    private String uploadPath;

    @Transactional
    public LabReportResponse uploadReport(UUID labUserId, UploadReportRequest request, MultipartFile file) {
        Laboratory laboratory = laboratoryService.getLaboratoryEntityByUserId(labUserId);
        Patient patient = patientService.getPatientEntity(request.getPatientId());

        // Check if lab has permission to upload for this patient
        if (!labPatientAccessRepository.existsByLaboratoryIdAndPatientIdAndUploadAllowedTrue(
                laboratory.getId(), patient.getId())) {
            throw new ForbiddenException("Laboratory does not have permission to upload reports for this patient");
        }

        // Save file
        String filePath = saveFile(file, patient.getId());

        LabReport report = LabReport.builder()
                .laboratory(laboratory)
                .patient(patient)
                .reportType(request.getReportType())
                .title(request.getTitle())
                .description(request.getDescription())
                .filePath(filePath)
                .fileName(file.getOriginalFilename())
                .fileContentType(file.getContentType())
                .fileSize(file.getSize())
                .build();

        report = reportRepository.save(report);

        // Notify patient
        notificationService.notifyNewLabReport(report);

        log.info("Lab report uploaded: {} by lab {} for patient {}", 
                report.getId(), laboratory.getId(), patient.getId());

        return LabReportResponse.fromEntity(report);
    }

    @Transactional(readOnly = true)
    public LabReportResponse getReportById(UUID reportId, UUID userId, String role) {
        LabReport report = getReportEntity(reportId);

        // Verify access
        switch (role) {
            case "PATIENT" -> {
                Patient patient = patientService.getPatientEntityByUserId(userId);
                if (!report.getPatient().getId().equals(patient.getId())) {
                    throw new ForbiddenException("You can only view your own reports");
                }
            }
            case "DOCTOR" -> {
                Doctor doctor = doctorService.getDoctorEntityByUserId(userId);
                if (!permissionRepository.existsByReportIdAndDoctorId(reportId, doctor.getId())) {
                    throw new ForbiddenException("You don't have permission to view this report");
                }
            }
            case "LABORATORY" -> {
                Laboratory lab = laboratoryService.getLaboratoryEntityByUserId(userId);
                if (!report.getLaboratory().getId().equals(lab.getId())) {
                    throw new ForbiddenException("You can only view reports from your laboratory");
                }
            }
            default -> throw new ForbiddenException("Invalid role");
        }

        return LabReportResponse.fromEntity(report);
    }

    @Transactional(readOnly = true)
    public Page<LabReportResponse> getPatientReports(UUID patientUserId, Pageable pageable) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        return reportRepository.findByPatientId(patient.getId(), pageable)
                .map(LabReportResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<LabReportResponse> getLaboratoryReports(UUID labUserId, Pageable pageable) {
        Laboratory lab = laboratoryService.getLaboratoryEntityByUserId(labUserId);
        return reportRepository.findByLaboratoryId(lab.getId(), pageable)
                .map(LabReportResponse::fromEntity);
    }

    @Transactional
    public ReportPermissionResponse grantReportPermission(UUID patientUserId, UUID reportId, GrantPermissionRequest request) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        LabReport report = getReportEntity(reportId);
        Doctor doctor = doctorService.getDoctorEntity(request.getDoctorId());

        // Verify patient owns this report
        if (!report.getPatient().getId().equals(patient.getId())) {
            throw new ForbiddenException("You can only manage permissions for your own reports");
        }

        // Check if permission already exists
        if (permissionRepository.existsByReportIdAndDoctorId(reportId, doctor.getId())) {
            throw new ResourceAlreadyExistsException("Permission already granted to this doctor");
        }

        ReportPermission permission = ReportPermission.builder()
                .report(report)
                .doctor(doctor)
                .grantedByPatient(patient)
                .build();

        permission = permissionRepository.save(permission);

        // Notify doctor
        notificationService.notifyReportAccessGranted(permission);

        log.info("Report permission granted: report {} to doctor {} by patient {}",
                reportId, doctor.getId(), patient.getId());

        return ReportPermissionResponse.fromEntity(permission);
    }

    @Transactional
    public void revokeReportPermission(UUID patientUserId, UUID reportId, UUID doctorId) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        LabReport report = getReportEntity(reportId);

        // Verify patient owns this report
        if (!report.getPatient().getId().equals(patient.getId())) {
            throw new ForbiddenException("You can only manage permissions for your own reports");
        }

        permissionRepository.deleteByReportIdAndDoctorId(reportId, doctorId);
        log.info("Report permission revoked: report {} from doctor {}", reportId, doctorId);
    }

    @Transactional(readOnly = true)
    public List<ReportPermissionResponse> getReportPermissions(UUID patientUserId, UUID reportId) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        LabReport report = getReportEntity(reportId);

        if (!report.getPatient().getId().equals(patient.getId())) {
            throw new ForbiddenException("You can only view permissions for your own reports");
        }

        return permissionRepository.findByReportId(reportId).stream()
                .map(ReportPermissionResponse::fromEntity)
                .toList();
    }

    @Transactional
    public LabPatientAccessResponse grantLabAccess(UUID patientUserId, GrantLabAccessRequest request) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        Laboratory laboratory = laboratoryService.getLaboratoryEntity(request.getLaboratoryId());

        // Check if access already exists
        var existingAccess = labPatientAccessRepository.findByLaboratoryIdAndPatientId(
                laboratory.getId(), patient.getId());
        
        if (existingAccess.isPresent()) {
            throw new ResourceAlreadyExistsException("Access already granted to this laboratory");
        }

        LabPatientAccess access = LabPatientAccess.builder()
                .laboratory(laboratory)
                .patient(patient)
                .uploadAllowed(true)
                .build();

        access = labPatientAccessRepository.save(access);
        log.info("Lab access granted: lab {} for patient {}", laboratory.getId(), patient.getId());

        return LabPatientAccessResponse.fromEntity(access);
    }

    @Transactional
    public void revokeLabAccess(UUID patientUserId, UUID laboratoryId) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        
        labPatientAccessRepository.deleteByLaboratoryIdAndPatientId(laboratoryId, patient.getId());
        log.info("Lab access revoked: lab {} for patient {}", laboratoryId, patient.getId());
    }

    @Transactional(readOnly = true)
    public Page<LabPatientAccessResponse> getPatientLabAccess(UUID patientUserId, Pageable pageable) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        return labPatientAccessRepository.findByPatientId(patient.getId(), pageable)
                .map(LabPatientAccessResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<LabPatientAccessResponse> getLaboratoryPatients(UUID labUserId, Pageable pageable) {
        Laboratory lab = laboratoryService.getLaboratoryEntityByUserId(labUserId);
        return labPatientAccessRepository.findByLaboratoryId(lab.getId(), pageable)
                .map(LabPatientAccessResponse::fromEntity);
    }

    private LabReport getReportEntity(UUID reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab report", "id", reportId));
    }

    private String saveFile(MultipartFile file, UUID patientId) {
        try {
            Path uploadDir = Paths.get(uploadPath, "reports", patientId.toString());
            Files.createDirectories(uploadDir);

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath);

            return filePath.toString();
        } catch (IOException e) {
            log.error("Failed to save file", e);
            throw new BadRequestException("Failed to save file: " + e.getMessage());
        }
    }
}
