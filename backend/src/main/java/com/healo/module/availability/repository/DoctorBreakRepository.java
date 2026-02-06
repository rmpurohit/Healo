package com.healo.module.availability.repository;

import com.healo.module.availability.entity.DoctorBreak;
import com.healo.module.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorBreakRepository extends JpaRepository<DoctorBreak, UUID> {

    List<DoctorBreak> findByDoctor(Doctor doctor);

    List<DoctorBreak> findByDoctorId(UUID doctorId);

    List<DoctorBreak> findByDoctorIdAndDayOfWeek(UUID doctorId, DayOfWeek dayOfWeek);

    void deleteByDoctor(Doctor doctor);
}
