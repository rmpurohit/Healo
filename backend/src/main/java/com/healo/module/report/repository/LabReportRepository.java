package com.healo.module.report.repository;

import com.healo.module.report.entity.LabReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LabReportRepository extends JpaRepository<LabReport, UUID> {

    Page<LabReport> findByPatientId(UUID patientId, Pageable pageable);

    Page<LabReport> findByLaboratoryId(UUID laboratoryId, Pageable pageable);

    Page<LabReport> findByPatientIdAndLaboratoryId(UUID patientId, UUID laboratoryId, Pageable pageable);
}
