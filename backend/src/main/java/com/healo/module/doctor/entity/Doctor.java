package com.healo.module.doctor.entity;

import com.healo.common.BaseEntity;
import com.healo.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;

@Entity
@Table(name = "doctors", indexes = {
    @Index(name = "idx_doctor_specialty", columnList = "specialty"),
    @Index(name = "idx_doctor_user", columnList = "user_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MedicalSpecialty specialty;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    private String phone;

    private String bio;

    private String profileImageUrl;

    @Column(nullable = false)
    @Builder.Default
    private boolean acceptingPatients = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_off")
    private DayOfWeek dayOff; // Optional weekday off (MONDAY-FRIDAY only)

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
