package com.healo.module.laboratory.entity;

import com.healo.common.BaseEntity;
import com.healo.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "laboratories", indexes = {
    @Index(name = "idx_laboratory_user", columnList = "user_id", unique = true),
    @Index(name = "idx_laboratory_license", columnList = "license_number", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Laboratory extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    private String phone;

    private String address;

    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
