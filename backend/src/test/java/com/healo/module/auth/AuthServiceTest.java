package com.healo.module.auth;

import com.healo.common.exception.ApplicationExceptions.ResourceAlreadyExistsException;
import com.healo.module.auth.dto.AuthDTOs.*;
import com.healo.module.auth.entity.RefreshToken;
import com.healo.module.auth.entity.User;
import com.healo.module.auth.entity.User.UserRole;
import com.healo.module.auth.repository.RefreshTokenRepository;
import com.healo.module.auth.repository.UserRepository;
import com.healo.module.auth.service.AuthService;
import com.healo.module.auth.service.JwtService;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.entity.MedicalSpecialty;
import com.healo.module.doctor.repository.DoctorRepository;
import com.healo.module.laboratory.repository.LaboratoryRepository;
import com.healo.module.patient.entity.Patient;
import com.healo.module.patient.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private DoctorRepository doctorRepository;
    
    @Mock
    private PatientRepository patientRepository;
    
    @Mock
    private LaboratoryRepository laboratoryRepository;
    
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtService jwtService;
    
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Doctor testDoctor;
    private Patient testPatient;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .role(UserRole.PATIENT)
                .verified(false)
                .enabled(true)
                .build();

        testDoctor = Doctor.builder()
                .user(testUser)
                .firstName("John")
                .lastName("Doe")
                .specialty(MedicalSpecialty.GENERAL_PRACTICE)
                .licenseNumber("DOC123")
                .build();

        testPatient = Patient.builder()
                .user(testUser)
                .firstName("Jane")
                .lastName("Doe")
                .build();
    }

    @Nested
    @DisplayName("Doctor Registration Tests")
    class DoctorRegistrationTests {

        @Test
        @DisplayName("Should register doctor successfully")
        void shouldRegisterDoctorSuccessfully() {
            // Given
            RegisterDoctorRequest request = RegisterDoctorRequest.builder()
                    .email("doctor@example.com")
                    .password("password123")
                    .firstName("John")
                    .lastName("Doe")
                    .specialty("GENERAL_PRACTICE")
                    .licenseNumber("DOC123")
                    .build();

            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User user = inv.getArgument(0);
                user.setId(UUID.randomUUID());
                return user;
            });
            when(doctorRepository.save(any(Doctor.class))).thenAnswer(inv -> inv.getArgument(0));
            when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
            when(jwtService.generateRefreshToken()).thenReturn("refresh-token");
            when(jwtService.getRefreshExpiration()).thenReturn(604800000L);
            when(jwtService.getAccessTokenExpiration()).thenReturn(86400000L);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            AuthResponse response = authService.registerDoctor(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("access-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
            assertThat(response.getUser().getRole()).isEqualTo(UserRole.DOCTOR);
            assertThat(response.getUser().getFirstName()).isEqualTo("John");

            verify(userRepository).existsByEmail("doctor@example.com");
            verify(userRepository).save(any(User.class));
            verify(doctorRepository).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void shouldThrowExceptionWhenEmailExists() {
            // Given
            RegisterDoctorRequest request = RegisterDoctorRequest.builder()
                    .email("existing@example.com")
                    .password("password123")
                    .firstName("John")
                    .lastName("Doe")
                    .specialty("GENERAL_PRACTICE")
                    .licenseNumber("DOC123")
                    .build();

            when(userRepository.existsByEmail(anyString())).thenReturn(true);

            // When/Then
            assertThatThrownBy(() -> authService.registerDoctor(request))
                    .isInstanceOf(ResourceAlreadyExistsException.class)
                    .hasMessageContaining("Email already registered");

            verify(userRepository).existsByEmail("existing@example.com");
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Patient Registration Tests")
    class PatientRegistrationTests {

        @Test
        @DisplayName("Should register patient successfully")
        void shouldRegisterPatientSuccessfully() {
            // Given
            RegisterPatientRequest request = RegisterPatientRequest.builder()
                    .email("patient@example.com")
                    .password("password123")
                    .firstName("Jane")
                    .lastName("Doe")
                    .build();

            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User user = inv.getArgument(0);
                user.setId(UUID.randomUUID());
                return user;
            });
            when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));
            when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
            when(jwtService.generateRefreshToken()).thenReturn("refresh-token");
            when(jwtService.getRefreshExpiration()).thenReturn(604800000L);
            when(jwtService.getAccessTokenExpiration()).thenReturn(86400000L);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            AuthResponse response = authService.registerPatient(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getUser().getRole()).isEqualTo(UserRole.PATIENT);
            assertThat(response.getUser().getFirstName()).isEqualTo("Jane");

            verify(patientRepository).save(any(Patient.class));
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully")
        void shouldLoginSuccessfully() {
            // Given
            LoginRequest request = LoginRequest.builder()
                    .email("test@example.com")
                    .password("password123")
                    .build();

            testUser.setRole(UserRole.PATIENT);

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
            when(patientRepository.findByUser(any(User.class))).thenReturn(Optional.of(testPatient));
            when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
            when(jwtService.generateRefreshToken()).thenReturn("refresh-token");
            when(jwtService.getRefreshExpiration()).thenReturn(604800000L);
            when(jwtService.getAccessTokenExpiration()).thenReturn(86400000L);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            AuthResponse response = authService.login(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("access-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        }
    }

    @Nested
    @DisplayName("Token Refresh Tests")
    class TokenRefreshTests {

        @Test
        @DisplayName("Should refresh token successfully")
        void shouldRefreshTokenSuccessfully() {
            // Given
            RefreshTokenRequest request = RefreshTokenRequest.builder()
                    .refreshToken("valid-refresh-token")
                    .build();

            RefreshToken refreshToken = RefreshToken.builder()
                    .token("valid-refresh-token")
                    .user(testUser)
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .revoked(false)
                    .build();

            testUser.setRole(UserRole.PATIENT);

            when(refreshTokenRepository.findByToken(anyString())).thenReturn(Optional.of(refreshToken));
            when(patientRepository.findByUser(any(User.class))).thenReturn(Optional.of(testPatient));
            when(jwtService.generateAccessToken(any(User.class))).thenReturn("new-access-token");
            when(jwtService.generateRefreshToken()).thenReturn("new-refresh-token");
            when(jwtService.getRefreshExpiration()).thenReturn(604800000L);
            when(jwtService.getAccessTokenExpiration()).thenReturn(86400000L);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            AuthResponse response = authService.refreshToken(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("new-access-token");
            assertThat(response.getRefreshToken()).isEqualTo("new-refresh-token");
            assertThat(refreshToken.isRevoked()).isTrue();
        }
    }
}
