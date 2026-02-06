package com.healo.module.auth.service;

import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.auth.dto.AuthDTOs.*;
import com.healo.module.auth.entity.RefreshToken;
import com.healo.module.auth.entity.User;
import com.healo.module.auth.entity.User.UserRole;
import com.healo.module.auth.repository.RefreshTokenRepository;
import com.healo.module.auth.repository.UserRepository;
import com.healo.module.auth.service.UserProfileResolver.UserProfile;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.entity.MedicalSpecialty;
import com.healo.module.doctor.repository.DoctorRepository;
import com.healo.module.laboratory.entity.Laboratory;
import com.healo.module.laboratory.repository.LaboratoryRepository;
import com.healo.module.patient.entity.Patient;
import com.healo.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Service handling authentication operations: registration, login, token refresh, logout.
 * 
 * Design Patterns Used:
 * - Factory Pattern: Uses AuthResponseFactory for creating auth responses
 * - Strategy Pattern (implicit): UserProfileResolver handles role-based profile resolution
 * 
 * SOLID Principles:
 * - SRP: Handles only authentication-related operations
 * - OCP: New user types can be added via UserProfileResolver without modifying this class
 * - DIP: Depends on abstractions (repositories, services) injected via constructor
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final LaboratoryRepository laboratoryRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    
    // Extracted components following SRP
    private final UserProfileResolver profileResolver;
    private final AuthResponseFactory authResponseFactory;

    @Transactional
    public AuthResponse registerDoctor(RegisterDoctorRequest request) {
        validateEmailNotExists(request.getEmail());

        User user = createAndSaveUser(request.getEmail(), request.getPassword(), UserRole.DOCTOR);

        Doctor doctor = Doctor.builder()
                .user(user)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .specialty(MedicalSpecialty.fromDisplayName(request.getSpecialty()))
                .licenseNumber(request.getLicenseNumber())
                .phone(request.getPhone())
                .build();
        doctorRepository.save(doctor);

        log.info("Doctor registered: {}", user.getEmail());
        return authResponseFactory.create(user, UserProfile.of(doctor.getFirstName(), doctor.getLastName()));
    }

    @Transactional
    public AuthResponse registerPatient(RegisterPatientRequest request) {
        validateEmailNotExists(request.getEmail());

        User user = createAndSaveUser(request.getEmail(), request.getPassword(), UserRole.PATIENT);

        Patient patient = Patient.builder()
                .user(user)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .dateOfBirth(parseDate(request.getDateOfBirth()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();
        patientRepository.save(patient);

        log.info("Patient registered: {}", user.getEmail());
        return authResponseFactory.create(user, UserProfile.of(patient.getFirstName(), patient.getLastName()));
    }

    @Transactional
    public AuthResponse registerLaboratory(RegisterLaboratoryRequest request) {
        validateEmailNotExists(request.getEmail());

        User user = createAndSaveUser(request.getEmail(), request.getPassword(), UserRole.LABORATORY);

        Laboratory laboratory = Laboratory.builder()
                .user(user)
                .name(request.getName())
                .licenseNumber(request.getLicenseNumber())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();
        laboratoryRepository.save(laboratory);

        log.info("Laboratory registered: {}", user.getEmail());
        return authResponseFactory.create(user, UserProfile.of(request.getName(), null));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        UserProfile profile = profileResolver.resolve(user);

        log.info("User logged in: {}", user.getEmail());
        return authResponseFactory.create(user, profile);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new UnauthorizedException("Refresh token is expired or revoked");
        }

        // Revoke old token (rotation for security)
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        User user = refreshToken.getUser();
        UserProfile profile = profileResolver.resolve(user);

        return authResponseFactory.create(user, profile);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }

    @Transactional
    public void requestPasswordReset(PasswordResetRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresent(user -> {
                    user.setPasswordResetToken(UUID.randomUUID().toString());
                    userRepository.save(user);
                    // TODO: Send email with reset link
                    log.info("Password reset requested: {}", request.getEmail());
                });
    }

    @Transactional
    public void confirmPasswordReset(PasswordResetConfirmRequest request) {
        User user = userRepository.findByPasswordResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        userRepository.save(user);

        refreshTokenRepository.revokeAllByUser(user);
        log.info("Password reset completed: {}", user.getEmail());
    }

    // ==================== Private Helper Methods ====================

    private void validateEmailNotExists(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("Email already registered");
        }
    }

    private User createAndSaveUser(String email, String password, UserRole role) {
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .verificationToken(UUID.randomUUID().toString())
                .build();
        return userRepository.save(user);
    }

    private LocalDate parseDate(String dateString) {
        return dateString != null ? LocalDate.parse(dateString) : null;
    }
}
