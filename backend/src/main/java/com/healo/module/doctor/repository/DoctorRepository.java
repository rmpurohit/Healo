package com.healo.module.doctor.repository;

import com.healo.module.auth.entity.User;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.entity.MedicalSpecialty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByUser(User user);

    Optional<Doctor> findByUserId(UUID userId);

    Page<Doctor> findBySpecialtyAndAcceptingPatientsTrue(MedicalSpecialty specialty, Pageable pageable);

    Page<Doctor> findByAcceptingPatientsTrue(Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.acceptingPatients = true " +
           "AND (:specialty IS NULL OR d.specialty = :specialty) " +
           "AND (LOWER(d.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Doctor> searchDoctors(
            @Param("specialty") MedicalSpecialty specialty,
            @Param("search") String search,
            Pageable pageable);

    boolean existsByLicenseNumber(String licenseNumber);
}
