package com.healo.module.report.repository;

import com.healo.module.report.entity.LabPatientAccess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LabPatientAccessRepository extends JpaRepository<LabPatientAccess, UUID> {

    Optional<LabPatientAccess> findByLaboratoryIdAndPatientId(UUID laboratoryId, UUID patientId);

    boolean existsByLaboratoryIdAndPatientIdAndUploadAllowedTrue(UUID laboratoryId, UUID patientId);

    Page<LabPatientAccess> findByPatientId(UUID patientId, Pageable pageable);

    Page<LabPatientAccess> findByLaboratoryId(UUID laboratoryId, Pageable pageable);

    void deleteByLaboratoryIdAndPatientId(UUID laboratoryId, UUID patientId);
}
