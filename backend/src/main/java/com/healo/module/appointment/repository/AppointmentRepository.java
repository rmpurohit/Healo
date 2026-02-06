package com.healo.module.appointment.repository;

import com.healo.module.appointment.entity.Appointment;
import com.healo.module.appointment.entity.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    Page<Appointment> findByDoctorId(UUID doctorId, Pageable pageable);

    Page<Appointment> findByPatientId(UUID patientId, Pageable pageable);

    Page<Appointment> findByDoctorIdAndStatus(UUID doctorId, AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByPatientIdAndStatus(UUID patientId, AppointmentStatus status, Pageable pageable);

    List<Appointment> findByDoctorIdAndStartTimeBetweenAndStatusIn(
            UUID doctorId, LocalDateTime start, LocalDateTime end, List<AppointmentStatus> statuses);

    boolean existsByDoctorIdAndStartTimeAndStatusIn(
            UUID doctorId, LocalDateTime startTime, List<AppointmentStatus> statuses);

    @Query("SELECT a FROM Appointment a WHERE a.status = :status AND a.createdAt < :cutoffTime")
    List<Appointment> findPendingAppointmentsOlderThan(
            @Param("status") AppointmentStatus status,
            @Param("cutoffTime") LocalDateTime cutoffTime);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.startTime >= :start AND a.startTime < :end " +
           "ORDER BY a.startTime ASC")
    List<Appointment> findDoctorAppointmentsForDateRange(
            @Param("doctorId") UUID doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId " +
           "AND a.startTime >= :now ORDER BY a.startTime ASC")
    Page<Appointment> findUpcomingPatientAppointments(
            @Param("patientId") UUID patientId,
            @Param("now") LocalDateTime now,
            Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
           "AND a.startTime >= :now AND a.status IN :statuses ORDER BY a.startTime ASC")
    Page<Appointment> findUpcomingDoctorAppointments(
            @Param("doctorId") UUID doctorId,
            @Param("now") LocalDateTime now,
            @Param("statuses") List<AppointmentStatus> statuses,
            Pageable pageable);
}
