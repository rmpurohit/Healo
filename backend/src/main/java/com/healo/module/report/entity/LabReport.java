package com.healo.module.report.entity;

import com.healo.common.BaseEntity;
import com.healo.module.laboratory.entity.Laboratory;
import com.healo.module.patient.entity.Patient;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lab_reports", indexes = {
    @Index(name = "idx_report_patient", columnList = "patient_id"),
    @Index(name = "idx_report_laboratory", columnList = "laboratory_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabReport extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "laboratory_id", nullable = false)
    private Laboratory laboratory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false)
    private String reportType;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private String filePath;

    private String fileName;

    private String fileContentType;

    private Long fileSize;
}
