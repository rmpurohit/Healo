package com.healo.module.availability.repository;

import com.healo.module.availability.entity.DoctorAvailability;
import com.healo.module.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, UUID> {

    List<DoctorAvailability> findByDoctorAndActiveTrue(Doctor doctor);

    List<DoctorAvailability> findByDoctorIdAndActiveTrue(UUID doctorId);

    List<DoctorAvailability> findByDoctorIdAndDayOfWeekAndActiveTrue(UUID doctorId, DayOfWeek dayOfWeek);

    void deleteByDoctor(Doctor doctor);
}
