package com.healo.module.availability.entity;

import com.healo.common.BaseEntity;
import com.healo.module.doctor.entity.Doctor;
import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Simplified schedule entity for doctor availability.
 *
 * Supports only weekdays (Mon-Fri) with 8 or 10 hour shifts.
 * Breaks are auto-calculated based on shift length.
 */
@Entity
@Table(name = "doctor_schedule", indexes = {
    @Index(name = "idx_schedule_doctor", columnList = "doctor_id"),
    @Index(name = "idx_schedule_effective", columnList = "doctor_id, day_of_week, effective_from")
}, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"doctor_id", "day_of_week", "effective_from"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorSchedule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 20)
    private DayOfWeek dayOfWeek;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "shift_length_hours", nullable = false)
    private int shiftLengthHours;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    /**
     * Calculate end time based on start time and shift length.
     */
    public LocalTime getEndTime() {
        return startTime.plusHours(shiftLengthHours);
    }

    /**
     * Calculate break start time.
     * - 8h shift: break after 4 hours
     * - 10h shift: break after 5 hours
     */
    public LocalTime getBreakStartTime() {
        int hoursUntilBreak = shiftLengthHours == 8 ? 4 : 5;
        return startTime.plusHours(hoursUntilBreak);
    }

    /**
     * Calculate break end time.
     * - 8h shift: 30 minute break
     * - 10h shift: 60 minute break
     */
    public LocalTime getBreakEndTime() {
        int breakDurationMinutes = shiftLengthHours == 8 ? 30 : 60;
        return getBreakStartTime().plusMinutes(breakDurationMinutes);
    }

    /**
     * Get break duration in minutes.
     */
    public int getBreakDurationMinutes() {
        return shiftLengthHours == 8 ? 30 : 60;
    }

    /**
     * Check if a given time falls within the break period.
     */
    public boolean isDuringBreak(LocalTime time) {
        LocalTime breakStart = getBreakStartTime();
        LocalTime breakEnd = getBreakEndTime();
        return !time.isBefore(breakStart) && time.isBefore(breakEnd);
    }

    /**
     * Check if a given time is within working hours (excluding break).
     */
    public boolean isWithinWorkingHours(LocalTime time, int slotDurationMinutes) {
        LocalTime slotEnd = time.plusMinutes(slotDurationMinutes);

        // Must be within overall shift
        if (time.isBefore(startTime) || slotEnd.isAfter(getEndTime())) {
            return false;
        }

        // Must not overlap with break
        LocalTime breakStart = getBreakStartTime();
        LocalTime breakEnd = getBreakEndTime();

        // Slot overlaps with break if it doesn't end before break starts
        // and doesn't start at or after break ends
        boolean overlapsBreak = !slotEnd.isBefore(breakStart) && time.isBefore(breakEnd)
                                && !(slotEnd.equals(breakStart)) && !time.equals(breakEnd);

        return !overlapsBreak;
    }
}
