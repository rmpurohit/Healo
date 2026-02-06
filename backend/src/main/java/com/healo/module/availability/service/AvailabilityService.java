package com.healo.module.availability.service;

import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.appointment.entity.Appointment;
import com.healo.module.appointment.entity.AppointmentStatus;
import com.healo.module.appointment.repository.AppointmentRepository;
import com.healo.module.availability.dto.AvailabilityDTOs.*;
import com.healo.module.availability.entity.DoctorAvailability;
import com.healo.module.availability.entity.DoctorBreak;
import com.healo.module.availability.entity.DoctorSchedule;
import com.healo.module.availability.repository.DoctorAvailabilityRepository;
import com.healo.module.availability.repository.DoctorBreakRepository;
import com.healo.module.availability.repository.DoctorScheduleRepository;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorBreakRepository breakRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorService doctorService;
    private final AppointmentRepository appointmentRepository;

    @Value("${app.appointment.slot-duration-minutes:30}")
    private int slotDurationMinutes;

    @Transactional(readOnly = true)
    public DoctorScheduleResponse getDoctorSchedule(UUID doctorId) {
        Doctor doctor = doctorService.getDoctorEntity(doctorId);
        
        List<AvailabilitySlotResponse> availabilitySlots = availabilityRepository
                .findByDoctorIdAndActiveTrue(doctorId)
                .stream()
                .map(AvailabilitySlotResponse::fromEntity)
                .toList();

        List<BreakSlotResponse> breakSlots = breakRepository
                .findByDoctorId(doctorId)
                .stream()
                .map(BreakSlotResponse::fromEntity)
                .toList();

        return DoctorScheduleResponse.builder()
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .availabilitySlots(availabilitySlots)
                .breakSlots(breakSlots)
                .build();
    }

    @Transactional
    public DoctorScheduleResponse setDoctorSchedule(UUID userId, SetScheduleRequest request) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(userId);

        // Validate schedule constraints
        validateScheduleConstraints(doctor, request);

        // Clear existing schedule
        availabilityRepository.deleteByDoctor(doctor);
        breakRepository.deleteByDoctor(doctor);

        // Create new availability slots
        if (request.getAvailabilitySlots() != null) {
            for (CreateAvailabilityRequest slot : request.getAvailabilitySlots()) {
                validateTimeRange(slot.getStartTime(), slot.getEndTime());
                
                DoctorAvailability availability = DoctorAvailability.builder()
                        .doctor(doctor)
                        .dayOfWeek(slot.getDayOfWeek())
                        .startTime(slot.getStartTime())
                        .endTime(slot.getEndTime())
                        .build();
                availabilityRepository.save(availability);
            }
        }

        // Create new break slots
        if (request.getBreakSlots() != null) {
            for (CreateBreakRequest slot : request.getBreakSlots()) {
                validateTimeRange(slot.getStartTime(), slot.getEndTime());
                
                DoctorBreak breakSlot = DoctorBreak.builder()
                        .doctor(doctor)
                        .dayOfWeek(slot.getDayOfWeek())
                        .startTime(slot.getStartTime())
                        .endTime(slot.getEndTime())
                        .build();
                breakRepository.save(breakSlot);
            }
        }

        log.info("Doctor schedule updated for doctor: {}", doctor.getId());
        return getDoctorSchedule(doctor.getId());
    }

    @Transactional
    public AvailabilitySlotResponse addAvailabilitySlot(UUID userId, CreateAvailabilityRequest request) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(userId);
        validateTimeRange(request.getStartTime(), request.getEndTime());

        DoctorAvailability availability = DoctorAvailability.builder()
                .doctor(doctor)
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        availability = availabilityRepository.save(availability);
        log.info("Availability slot added for doctor: {}", doctor.getId());
        
        return AvailabilitySlotResponse.fromEntity(availability);
    }

    @Transactional
    public BreakSlotResponse addBreakSlot(UUID userId, CreateBreakRequest request) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(userId);
        validateTimeRange(request.getStartTime(), request.getEndTime());

        DoctorBreak breakSlot = DoctorBreak.builder()
                .doctor(doctor)
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        breakSlot = breakRepository.save(breakSlot);
        log.info("Break slot added for doctor: {}", doctor.getId());
        
        return BreakSlotResponse.fromEntity(breakSlot);
    }

    @Transactional
    public void deleteAvailabilitySlot(UUID userId, UUID slotId) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(userId);
        DoctorAvailability slot = availabilityRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot", "id", slotId));

        if (!slot.getDoctor().getId().equals(doctor.getId())) {
            throw new ForbiddenException("You can only delete your own availability slots");
        }

        availabilityRepository.delete(slot);
        log.info("Availability slot deleted: {}", slotId);
    }

    @Transactional
    public void deleteBreakSlot(UUID userId, UUID slotId) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(userId);
        DoctorBreak slot = breakRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Break slot", "id", slotId));

        if (!slot.getDoctor().getId().equals(doctor.getId())) {
            throw new ForbiddenException("You can only delete your own break slots");
        }

        breakRepository.delete(slot);
        log.info("Break slot deleted: {}", slotId);
    }

    @Transactional(readOnly = true)
    public CalendarResponse getDoctorCalendar(UUID doctorId, LocalDate startDate, LocalDate endDate) {
        Doctor doctor = doctorService.getDoctorEntity(doctorId);

        // Limit to max 30 days
        if (endDate.isAfter(startDate.plusDays(30))) {
            endDate = startDate.plusDays(30);
        }

        List<DoctorAvailability> availabilities = availabilityRepository.findByDoctorIdAndActiveTrue(doctorId);
        List<DoctorBreak> breaks = breakRepository.findByDoctorId(doctorId);

        // Get existing appointments
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();
        List<Appointment> appointments = appointmentRepository
                .findByDoctorIdAndStartTimeBetweenAndStatusIn(
                        doctorId, startDateTime, endDateTime,
                        List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)
                );

        // Build calendar
        List<DayAvailability> days = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            DayOfWeek dayOfWeek = currentDate.getDayOfWeek();

            List<TimeSlot> slots = generateTimeSlotsForDay(
                    doctor, currentDate, dayOfWeek, availabilities, breaks, appointments
            );

            days.add(DayAvailability.builder()
                    .date(currentDate)
                    .dayOfWeek(dayOfWeek)
                    .dayName(dayOfWeek.toString())
                    .slots(slots)
                    .build());

            currentDate = currentDate.plusDays(1);
        }

        return CalendarResponse.builder()
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .startDate(startDate)
                .endDate(endDate)
                .days(days)
                .build();
    }

    private List<TimeSlot> generateTimeSlotsForDay(
            Doctor doctor,
            LocalDate date,
            DayOfWeek dayOfWeek,
            List<DoctorAvailability> availabilities,
            List<DoctorBreak> breaks,
            List<Appointment> appointments) {

        List<TimeSlot> slots = new ArrayList<>();

        // Return empty for weekends
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return slots;
        }

        // Return empty for doctor's day off
        if (doctor.getDayOff() != null && doctor.getDayOff() == dayOfWeek) {
            return slots;
        }

        // Get booked times for this day
        Map<LocalTime, UUID> bookedTimes = appointments.stream()
                .filter(a -> a.getStartTime().toLocalDate().equals(date))
                .collect(Collectors.toMap(
                        a -> a.getStartTime().toLocalTime(),
                        Appointment::getId,
                        (a, b) -> a
                ));

        // Try simplified schedule first
        Optional<DoctorSchedule> simplifiedSchedule = scheduleRepository
                .findEffectiveSchedule(doctor.getId(), dayOfWeek, date);

        if (simplifiedSchedule.isPresent()) {
            return generateSlotsFromSimplifiedSchedule(date, simplifiedSchedule.get(), bookedTimes);
        }

        // Fall back to legacy system
        List<DoctorAvailability> dayAvailabilities = availabilities.stream()
                .filter(a -> a.getDayOfWeek() == dayOfWeek)
                .toList();

        if (dayAvailabilities.isEmpty()) {
            return slots;
        }

        // Get breaks for this day (legacy)
        Set<LocalTime> breakTimes = new HashSet<>();
        breaks.stream()
                .filter(b -> b.getDayOfWeek() == dayOfWeek)
                .forEach(b -> {
                    LocalTime time = b.getStartTime();
                    while (time.isBefore(b.getEndTime())) {
                        breakTimes.add(time);
                        time = time.plusMinutes(slotDurationMinutes);
                    }
                });

        // Generate slots (legacy)
        for (DoctorAvailability availability : dayAvailabilities) {
            LocalTime time = availability.getStartTime();
            while (time.plusMinutes(slotDurationMinutes).compareTo(availability.getEndTime()) <= 0) {
                boolean isBreak = breakTimes.contains(time);
                UUID appointmentId = bookedTimes.get(time);
                boolean isBooked = appointmentId != null;
                boolean isPast = date.atTime(time).isBefore(LocalDateTime.now());

                slots.add(TimeSlot.builder()
                        .startTime(time)
                        .endTime(time.plusMinutes(slotDurationMinutes))
                        .available(!isBreak && !isBooked && !isPast)
                        .existingAppointmentId(appointmentId)
                        .build());

                time = time.plusMinutes(slotDurationMinutes);
            }
        }

        return slots.stream()
                .sorted(Comparator.comparing(TimeSlot::getStartTime))
                .toList();
    }

    private List<TimeSlot> generateSlotsFromSimplifiedSchedule(
            LocalDate date,
            DoctorSchedule schedule,
            Map<LocalTime, UUID> bookedTimes) {

        List<TimeSlot> slots = new ArrayList<>();

        LocalTime time = schedule.getStartTime();
        LocalTime endTime = schedule.getEndTime();
        LocalTime breakStart = schedule.getBreakStartTime();
        LocalTime breakEnd = schedule.getBreakEndTime();

        while (time.plusMinutes(slotDurationMinutes).compareTo(endTime) <= 0) {
            boolean isBreak = !time.isBefore(breakStart) && time.isBefore(breakEnd);
            UUID appointmentId = bookedTimes.get(time);
            boolean isBooked = appointmentId != null;
            boolean isPast = date.atTime(time).isBefore(LocalDateTime.now());

            slots.add(TimeSlot.builder()
                    .startTime(time)
                    .endTime(time.plusMinutes(slotDurationMinutes))
                    .available(!isBreak && !isBooked && !isPast)
                    .existingAppointmentId(appointmentId)
                    .build());

            time = time.plusMinutes(slotDurationMinutes);
        }

        return slots;
    }

    public boolean isSlotAvailable(UUID doctorId, LocalDateTime slotTime) {
        DayOfWeek dayOfWeek = slotTime.getDayOfWeek();
        LocalTime time = slotTime.toLocalTime();
        LocalDate date = slotTime.toLocalDate();

        // 1. Reject weekends
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }

        // 2. Reject doctor's day off
        Doctor doctor = doctorService.getDoctorEntity(doctorId);
        if (doctor.getDayOff() != null && doctor.getDayOff() == dayOfWeek) {
            return false;
        }

        // 3. Check simplified schedule first (new system)
        Optional<DoctorSchedule> simplifiedSchedule = scheduleRepository
                .findEffectiveSchedule(doctorId, dayOfWeek, date);

        if (simplifiedSchedule.isPresent()) {
            DoctorSchedule schedule = simplifiedSchedule.get();
            if (!schedule.isWithinWorkingHours(time, slotDurationMinutes)) {
                return false;
            }
        } else {
            // Fall back to legacy system
            List<DoctorAvailability> availabilities = availabilityRepository
                    .findByDoctorIdAndDayOfWeekAndActiveTrue(doctorId, dayOfWeek);

            boolean withinWorkingHours = availabilities.stream()
                    .anyMatch(a -> !time.isBefore(a.getStartTime()) &&
                                  time.plusMinutes(slotDurationMinutes).compareTo(a.getEndTime()) <= 0);

            if (!withinWorkingHours) {
                return false;
            }

            // Check if it's during a break (legacy system only)
            List<DoctorBreak> breaks = breakRepository.findByDoctorIdAndDayOfWeek(doctorId, dayOfWeek);
            boolean duringBreak = breaks.stream()
                    .anyMatch(b -> !time.isBefore(b.getStartTime()) && time.isBefore(b.getEndTime()));

            if (duringBreak) {
                return false;
            }
        }

        // 4. Check if slot is already booked
        boolean isBooked = appointmentRepository.existsByDoctorIdAndStartTimeAndStatusIn(
                doctorId, slotTime, List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)
        );

        return !isBooked;
    }

    private void validateTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new BadRequestException("Start time must be before end time");
        }
    }

    // ==================== Simplified Schedule Methods ====================

    /**
     * Set simplified schedule for a doctor.
     * Changes take effect from tomorrow.
     */
    @Transactional
    public SimplifiedScheduleResponse setSimplifiedSchedule(UUID userId, SetWeeklyScheduleRequest request) {
        Doctor doctor = doctorService.getDoctorEntityByUserId(userId);
        LocalDate effectiveFrom = LocalDate.now().plusDays(1);

        // Validate all schedule entries
        if (request.getSchedules() != null) {
            for (SetSimplifiedScheduleRequest entry : request.getSchedules()) {
                validateSimplifiedScheduleEntry(entry, doctor.getDayOff());
            }
        }

        // Deactivate future schedules
        scheduleRepository.deactivateFutureSchedules(doctor.getId(), effectiveFrom);

        // Create new schedule entries
        List<DoctorSchedule> savedSchedules = new ArrayList<>();
        if (request.getSchedules() != null) {
            for (SetSimplifiedScheduleRequest entry : request.getSchedules()) {
                DoctorSchedule schedule = DoctorSchedule.builder()
                        .doctor(doctor)
                        .dayOfWeek(entry.getDayOfWeek())
                        .startTime(entry.getStartTime())
                        .shiftLengthHours(entry.getShiftLengthHours())
                        .effectiveFrom(effectiveFrom)
                        .active(true)
                        .build();
                savedSchedules.add(scheduleRepository.save(schedule));
            }
        }

        log.info("Simplified schedule set for doctor: {}, effective from: {}", doctor.getId(), effectiveFrom);

        return SimplifiedScheduleResponse.builder()
                .doctorId(doctor.getId())
                .doctorName(doctor.getFullName())
                .dayOff(doctor.getDayOff())
                .schedules(savedSchedules.stream().map(ScheduleEntryResponse::fromEntity).toList())
                .effectiveFrom(effectiveFrom)
                .build();
    }

    /**
     * Get the current simplified schedule for a doctor.
     */
    @Transactional(readOnly = true)
    public SimplifiedScheduleResponse getSimplifiedSchedule(UUID doctorId) {
        Doctor doctor = doctorService.getDoctorEntity(doctorId);

        List<DoctorSchedule> schedules = scheduleRepository.findLatestScheduleByDoctor(doctorId);
        LocalDate effectiveFrom = schedules.isEmpty() ? null : schedules.get(0).getEffectiveFrom();

        return SimplifiedScheduleResponse.builder()
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .dayOff(doctor.getDayOff())
                .schedules(schedules.stream().map(ScheduleEntryResponse::fromEntity).toList())
                .effectiveFrom(effectiveFrom)
                .build();
    }

    private void validateSimplifiedScheduleEntry(SetSimplifiedScheduleRequest entry, DayOfWeek doctorDayOff) {
        // No weekends allowed
        if (entry.getDayOfWeek() == DayOfWeek.SATURDAY || entry.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new BadRequestException("Weekend days (Saturday, Sunday) are not allowed in schedule");
        }

        // Cannot schedule on doctor's day off
        if (doctorDayOff != null && entry.getDayOfWeek() == doctorDayOff) {
            throw new BadRequestException("Cannot set schedule for doctor's day off: " + doctorDayOff);
        }

        // Shift must be 8 or 10 hours
        if (entry.getShiftLengthHours() != 8 && entry.getShiftLengthHours() != 10) {
            throw new BadRequestException("Shift length must be 8 or 10 hours");
        }

        // Validate that shift doesn't extend past midnight
        LocalTime endTime = entry.getStartTime().plusHours(entry.getShiftLengthHours());
        if (endTime.isBefore(entry.getStartTime())) {
            throw new BadRequestException("Shift cannot extend past midnight");
        }
    }

    private void validateScheduleConstraints(Doctor doctor, SetScheduleRequest request) {
        // Placeholder for any existing validation logic
    }
}
