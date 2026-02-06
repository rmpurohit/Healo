package com.healo.module.appointment.service;

import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.appointment.entity.Appointment;
import com.healo.module.appointment.entity.AppointmentStatus;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.repository.DoctorRepository;
import com.healo.module.patient.entity.Patient;
import com.healo.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Validates appointment-related business rules.
 * 
 * SOLID Principles:
 * - SRP: Only responsible for appointment validation logic
 * - OCP: New validation rules can be added without modifying existing ones
 */
@Component
@RequiredArgsConstructor
public class AppointmentValidator {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    /**
     * Validates that a doctor owns an appointment.
     */
    public void validateDoctorOwnership(Doctor doctor, Appointment appointment) {
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ForbiddenException("You can only manage your own appointments");
        }
    }

    /**
     * Validates appointment is in expected status.
     */
    public void validateStatus(Appointment appointment, AppointmentStatus expectedStatus) {
        if (appointment.getStatus() != expectedStatus) {
            throw new BusinessRuleException(
                    String.format("Appointment must be in %s status, but is in %s status",
                            expectedStatus, appointment.getStatus())
            );
        }
    }

    /**
     * Validates appointment is not already cancelled.
     */
    public void validateNotCancelled(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.CANCELLED ||
            appointment.getStatus() == AppointmentStatus.AUTO_CANCELLED) {
            throw new BusinessRuleException("Appointment is already cancelled");
        }
    }

    /**
     * Validates that start time is in the future.
     */
    public void validateFutureTime(LocalDateTime startTime) {
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cannot book appointments in the past");
        }
    }

    /**
     * Validates that the appointment is not on a weekend.
     */
    public void validateNotWeekend(LocalDateTime startTime) {
        DayOfWeek dayOfWeek = startTime.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            throw new BadRequestException("Appointments cannot be booked on weekends");
        }
    }

    /**
     * Validates that the appointment is not on the doctor's day off.
     */
    public void validateNotDayOff(Doctor doctor, LocalDateTime startTime) {
        DayOfWeek dayOff = doctor.getDayOff();
        if (dayOff != null && dayOff == startTime.getDayOfWeek()) {
            throw new BadRequestException("Doctor is not available on " + dayOff);
        }
    }

    /**
     * Determines the ownership context of a user for an appointment.
     * Returns ownership info without throwing exceptions.
     * 
     * @param userId The user ID to check
     * @param appointment The appointment to check ownership against
     * @return OwnershipContext with doctor/patient flags
     */
    public OwnershipContext determineOwnership(UUID userId, Appointment appointment) {
        boolean isDoctor = checkDoctorOwnership(userId, appointment);
        boolean isPatient = checkPatientOwnership(userId, appointment);
        
        return new OwnershipContext(isDoctor, isPatient);
    }

    /**
     * Requires that user has ownership of the appointment (either as doctor or patient).
     * Throws ForbiddenException if user has no ownership.
     * 
     * Naming: require{X} - indicates validation that throws on failure
     */
    public OwnershipContext requireOwnership(UUID userId, Appointment appointment) {
        OwnershipContext context = determineOwnership(userId, appointment);
        
        if (!context.hasAnyOwnership()) {
            throw new ForbiddenException("You can only cancel your own appointments");
        }
        
        return context;
    }

    private boolean checkDoctorOwnership(UUID userId, Appointment appointment) {
        Optional<Doctor> doctorOpt = doctorRepository.findByUserId(userId);
        return doctorOpt
                .map(doctor -> appointment.getDoctor().getId().equals(doctor.getId()))
                .orElse(false);
    }

    private boolean checkPatientOwnership(UUID userId, Appointment appointment) {
        Optional<Patient> patientOpt = patientRepository.findByUserId(userId);
        return patientOpt
                .map(patient -> appointment.getPatient().getId().equals(patient.getId()))
                .orElse(false);
    }

    /**
     * Record holding ownership context information.
     */
    public record OwnershipContext(boolean isDoctor, boolean isPatient) {
        public boolean hasAnyOwnership() {
            return isDoctor || isPatient;
        }

        public String getCancelledBy() {
            return isDoctor ? "doctor" : "patient";
        }
    }
}
