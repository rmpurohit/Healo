package com.healo.module.report.repository;

import com.healo.module.report.entity.ReportPermission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportPermissionRepository extends JpaRepository<ReportPermission, UUID> {

    Optional<ReportPermission> findByReportIdAndDoctorId(UUID reportId, UUID doctorId);

    List<ReportPermission> findByReportId(UUID reportId);

    boolean existsByReportIdAndDoctorId(UUID reportId, UUID doctorId);

    void deleteByReportIdAndDoctorId(UUID reportId, UUID doctorId);

    @Query("SELECT rp.report FROM ReportPermission rp WHERE rp.doctor.id = :doctorId")
    Page<UUID> findReportIdsByDoctorId(@Param("doctorId") UUID doctorId, Pageable pageable);
}
