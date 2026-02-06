package com.healo.module.laboratory.repository;

import com.healo.module.auth.entity.User;
import com.healo.module.laboratory.entity.Laboratory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LaboratoryRepository extends JpaRepository<Laboratory, UUID> {

    Optional<Laboratory> findByUser(User user);

    Optional<Laboratory> findByUserId(UUID userId);

    Page<Laboratory> findByActiveTrue(Pageable pageable);

    boolean existsByLicenseNumber(String licenseNumber);
}
