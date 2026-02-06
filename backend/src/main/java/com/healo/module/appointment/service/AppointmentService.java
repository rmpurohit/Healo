package com.healo.module.appointment.service;

import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.appointment.dto.AppointmentDTOs.*;
import com.healo.module.appointment.entity.Appointment;
import com.healo.module.appointment.entity.AppointmentStatus;
import com.healo.module.appointment.repository.AppointmentRepository;
import com.healo.module.appointment.service.AppointmentValidator.OwnershipContext;
import com.healo.module.availability.service.AvailabilityService;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.service.DoctorService;
import com.healo.module.notification.service.NotificationService;
import com.healo.module.patient.entity.Patient;
import com.healo.module.patient.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service handling appointment operations.
 * 
 * Design Patterns Used:
 * - Repository Pattern: Uses AppointmentRepository for data access
 * - Observer Pattern (implicit): NotificationService observes appointment changes
 * 
 * SOLID Principles:
 * - SRP: Delegates validation to AppointmentValidator
 * - DIP: Depends on service abstractions, not concrete implementations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AvailabilityService availabilityService;
    private final NotificationService notificationService;
    private final AppointmentValidator validator;

    @Value("${app.appointment.slot-duration-minutes:30}")
    private int slotDurationMinutes;

    @Value("${app.appointment.auto-cancel-hours:3}")
    private int autoCancelHours;

    @Transactional
    public AppointmentResponse createAppointment(UUID patientUserId, CreateAppointmentRequest request) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        Doctor doctor = doctorService.getDoctorEntity(request.getDoctorId());

        // Validation
        validator.validateFutureTime(request.getStartTime());
        validator.validateNotWeekend(request.getStartTime());
        validator.validateNotDayOff(doctor, request.getStartTime());
        validateSlotAvailability(doctor.getId(), request.getStartTime());

        Appointment appointment = buildAppointment(doctor, patient, request);
        appointment = appointmentRepository.save(appointment);

        notificationService.notifyNewAppointmentRequest(appointment);

        log.info("Appointment created: {} for patient {} with doctor {}",
                appointment.getId(), patient.getId(), doctor.getId());

        return AppointmentResponse.fromEntity(appointment);
    }

    @Transactional
    public AppointmentResponse confirmAppointment(UUID doctorUserId, UUID appointmentId) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(doctorUserId);
        Appointment appointment = findById(appointmentId);

        validator.validateDoctorOwnership(doctor, appointment);
        validator.validateStatus(appointment, AppointmentStatus.PENDING);

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setConfirmedAt(LocalDateTime.now());
        appointment = appointmentRepository.save(appointment);

        notificationService.notifyAppointmentConfirmed(appointment);

        log.info("Appointment confirmed: {}", appointmentId);
        return AppointmentResponse.fromEntity(appointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointment(UUID userId, UUID appointmentId, CancelAppointmentRequest request) {
        Appointment appointment = findById(appointmentId);

        // Validate ownership and get context
        OwnershipContext ownership = validator.requireOwnership(userId, appointment);
        validator.validateNotCancelled(appointment);

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancellationReason(request.getCancellationReason());
        appointment = appointmentRepository.save(appointment);

        notificationService.notifyAppointmentCancelled(appointment, ownership.getCancelledBy());

        log.info("Appointment cancelled: {}", appointmentId);
        return AppointmentResponse.fromEntity(appointment);
    }

    @Transactional
    public AppointmentResponse completeAppointment(UUID doctorUserId, UUID appointmentId, UpdateAppointmentRequest request) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(doctorUserId);
        Appointment appointment = findById(appointmentId);

        validator.validateDoctorOwnership(doctor, appointment);
        validator.validateStatus(appointment, AppointmentStatus.CONFIRMED);

        appointment.setStatus(AppointmentStatus.COMPLETED);
        if (request != null && request.getNotes() != null) {
            appointment.setNotes(request.getNotes());
        }
        appointment = appointmentRepository.save(appointment);

        log.info("Appointment completed: {}", appointmentId);
        return AppointmentResponse.fromEntity(appointment);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(UUID appointmentId) {
        return AppointmentResponse.fromEntity(findById(appointmentId));
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getDoctorAppointments(UUID doctorUserId, AppointmentStatus status, Pageable pageable) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(doctorUserId);
        
        Page<Appointment> appointments = (status != null)
                ? appointmentRepository.findByDoctorIdAndStatus(doctor.getId(), status, pageable)
                : appointmentRepository.findByDoctorId(doctor.getId(), pageable);

        return appointments.map(AppointmentResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getPatientAppointments(UUID patientUserId, AppointmentStatus status, Pageable pageable) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        
        Page<Appointment> appointments = (status != null)
                ? appointmentRepository.findByPatientIdAndStatus(patient.getId(), status, pageable)
                : appointmentRepository.findByPatientId(patient.getId(), pageable);

        return appointments.map(AppointmentResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getUpcomingDoctorAppointments(UUID doctorUserId, Pageable pageable) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(doctorUserId);
        return appointmentRepository.findUpcomingDoctorAppointments(
                doctor.getId(),
                LocalDateTime.now(),
                List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED),
                pageable
        ).map(AppointmentResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getUpcomingPatientAppointments(UUID patientUserId, Pageable pageable) {
        Patient patient = patientService.getPatientEntityByUserId(patientUserId);
        return appointmentRepository.findUpcomingPatientAppointments(
                patient.getId(),
                LocalDateTime.now(),
                pageable
        ).map(AppointmentResponse::fromEntity);
    }

    /**
     * Scheduled task to auto-cancel pending appointments after configured hours.
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void autoCancelExpiredAppointments() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(autoCancelHours);

        List<Appointment> expiredAppointments = appointmentRepository
                .findPendingAppointmentsOlderThan(AppointmentStatus.PENDING, cutoffTime);

        expiredAppointments.forEach(this::autoCancelAppointment);

        if (!expiredAppointments.isEmpty()) {
            log.info("Auto-cancelled {} expired appointments", expiredAppointments.size());
        }
    }

    // ==================== Private Helper Methods ====================

    private Appointment findById(UUID appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));
    }

    private void validateSlotAvailability(UUID doctorId, LocalDateTime startTime) {
        if (!availabilityService.isSlotAvailable(doctorId, startTime)) {
            throw new BusinessRuleException("The selected time slot is not available");
        }
    }

    private Appointment buildAppointment(Doctor doctor, Patient patient, CreateAppointmentRequest request) {
        return Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .startTime(request.getStartTime())
                .endTime(request.getStartTime().plusMinutes(slotDurationMinutes))
                .reason(request.getReason())
                .status(AppointmentStatus.PENDING)
                .build();
    }

    private void autoCancelAppointment(Appointment appointment) {
        appointment.setStatus(AppointmentStatus.AUTO_CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancellationReason(
                "Auto-cancelled: Doctor did not respond within " + autoCancelHours + " hours"
        );
        appointmentRepository.save(appointment);

        notificationService.notifyAppointmentAutoCancelled(appointment);
        log.info("Auto-cancelled expired appointment: {}", appointment.getId());
    }
}
