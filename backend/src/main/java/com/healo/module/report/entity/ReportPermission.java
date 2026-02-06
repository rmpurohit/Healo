package com.healo.module.report.entity;

import com.healo.common.BaseEntity;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "report_permissions", indexes = {
    @Index(name = "idx_permission_report", columnList = "report_id"),
    @Index(name = "idx_permission_doctor", columnList = "doctor_id")
}, uniqueConstraints = {
    @UniqueConstraint(columnNames = {"report_id", "doctor_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportPermission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private LabReport report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "granted_by_patient_id", nullable = false)
    private Patient grantedByPatient;
}
