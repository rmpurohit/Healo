package com.healo.module.availability.repository;

import com.healo.module.availability.entity.DoctorSchedule;
import com.healo.module.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, UUID> {

    /**
     * Find the effective schedule for a specific day.
     * Gets the most recent schedule that is effective on or before the given date.
     */
    @Query("""
        SELECT s FROM DoctorSchedule s
        WHERE s.doctor.id = :doctorId
        AND s.dayOfWeek = :dayOfWeek
        AND s.effectiveFrom <= :date
        AND s.active = true
        ORDER BY s.effectiveFrom DESC
        LIMIT 1
        """)
    Optional<DoctorSchedule> findEffectiveSchedule(
            @Param("doctorId") UUID doctorId,
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("date") LocalDate date);

    /**
     * Find all effective schedules for a week (all days that have schedules effective for a date).
     */
    @Query("""
        SELECT s FROM DoctorSchedule s
        WHERE s.doctor.id = :doctorId
        AND s.effectiveFrom <= :date
        AND s.active = true
        AND s.effectiveFrom = (
            SELECT MAX(s2.effectiveFrom) FROM DoctorSchedule s2
            WHERE s2.doctor.id = s.doctor.id
            AND s2.dayOfWeek = s.dayOfWeek
            AND s2.effectiveFrom <= :date
            AND s2.active = true
        )
        ORDER BY s.dayOfWeek
        """)
    List<DoctorSchedule> findEffectiveScheduleForWeek(
            @Param("doctorId") UUID doctorId,
            @Param("date") LocalDate date);

    /**
     * Find all active schedules for a doctor (for display/management).
     */
    List<DoctorSchedule> findByDoctorIdAndActiveTrue(UUID doctorId);

    /**
     * Find schedules effective from a specific date onwards.
     */
    List<DoctorSchedule> findByDoctorIdAndEffectiveFromGreaterThanEqualAndActiveTrue(
            UUID doctorId, LocalDate fromDate);

    /**
     * Deactivate future schedules (soft delete).
     */
    @Modifying
    @Query("""
        UPDATE DoctorSchedule s
        SET s.active = false
        WHERE s.doctor.id = :doctorId
        AND s.effectiveFrom >= :fromDate
        """)
    int deactivateFutureSchedules(
            @Param("doctorId") UUID doctorId,
            @Param("fromDate") LocalDate fromDate);

    /**
     * Delete all schedules for a doctor (used when resetting).
     */
    void deleteByDoctor(Doctor doctor);

    /**
     * Check if a doctor has any simplified schedule configured.
     */
    boolean existsByDoctorIdAndActiveTrue(UUID doctorId);

    /**
     * Find the latest schedule entries (most recent effective_from per day).
     */
    @Query("""
        SELECT s FROM DoctorSchedule s
        WHERE s.doctor.id = :doctorId
        AND s.active = true
        AND NOT EXISTS (
            SELECT 1 FROM DoctorSchedule s2
            WHERE s2.doctor.id = s.doctor.id
            AND s2.dayOfWeek = s.dayOfWeek
            AND s2.effectiveFrom > s.effectiveFrom
            AND s2.active = true
        )
        ORDER BY s.dayOfWeek
        """)
    List<DoctorSchedule> findLatestScheduleByDoctor(@Param("doctorId") UUID doctorId);
}
