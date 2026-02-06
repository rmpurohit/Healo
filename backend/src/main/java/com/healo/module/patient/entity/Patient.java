package com.healo.module.patient.entity;

import com.healo.common.BaseEntity;
import com.healo.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "patients", indexes = {
    @Index(name = "idx_patient_user", columnList = "user_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private LocalDate dateOfBirth;

    private String phone;

    private String address;

    private String insuranceProvider;

    private String insuranceNumber;

    private String emergencyContactName;

    private String emergencyContactPhone;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
