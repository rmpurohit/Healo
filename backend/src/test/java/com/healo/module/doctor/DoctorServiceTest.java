package com.healo.module.doctor;

import com.healo.common.exception.ApplicationExceptions.ResourceNotFoundException;
import com.healo.module.auth.entity.User;
import com.healo.module.auth.entity.User.UserRole;
import com.healo.module.doctor.dto.DoctorDTOs.*;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.entity.MedicalSpecialty;
import com.healo.module.doctor.repository.DoctorRepository;
import com.healo.module.doctor.service.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorService doctorService;

    private User testUser;
    private Doctor testDoctor;
    private UUID doctorId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        doctorId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testUser = User.builder()
                .email("doctor@example.com")
                .passwordHash("hashedPassword")
                .role(UserRole.DOCTOR)
                .build();

        testDoctor = Doctor.builder()
                .user(testUser)
                .firstName("John")
                .lastName("Doe")
                .specialty(MedicalSpecialty.CARDIOLOGY)
                .licenseNumber("DOC123")
                .phone("+49123456789")
                .bio("Experienced cardiologist")
                .acceptingPatients(true)
                .build();
    }

    @Nested
    @DisplayName("Get All Doctors Tests")
    class GetAllDoctorsTests {

        @Test
        @DisplayName("Should return page of doctors accepting patients")
        void shouldReturnPageOfDoctors() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> doctorPage = new PageImpl<>(List.of(testDoctor));
            when(doctorRepository.findByAcceptingPatientsTrue(pageable)).thenReturn(doctorPage);

            // When
            Page<DoctorResponse> result = doctorService.getAllDoctors(pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getFullName()).isEqualTo("John Doe");
            assertThat(result.getContent().get(0).getSpecialty()).isEqualTo(MedicalSpecialty.CARDIOLOGY);

            verify(doctorRepository).findByAcceptingPatientsTrue(pageable);
        }
    }

    @Nested
    @DisplayName("Get Doctor By ID Tests")
    class GetDoctorByIdTests {

        @Test
        @DisplayName("Should return doctor when exists")
        void shouldReturnDoctorWhenExists() {
            // Given
            when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(testDoctor));

            // When
            DoctorResponse result = doctorService.getDoctorById(doctorId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(doctorId);
            assertThat(result.getFirstName()).isEqualTo("John");
            assertThat(result.getLastName()).isEqualTo("Doe");
            assertThat(result.getSpecialtyDisplayName()).isEqualTo("Cardiology");

            verify(doctorRepository).findById(doctorId);
        }

        @Test
        @DisplayName("Should throw exception when doctor not found")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(doctorRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> doctorService.getDoctorById(nonExistentId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Doctor not found");

            verify(doctorRepository).findById(nonExistentId);
        }
    }

    @Nested
    @DisplayName("Get Doctors By Specialty Tests")
    class GetDoctorsBySpecialtyTests {

        @Test
        @DisplayName("Should return doctors by specialty")
        void shouldReturnDoctorsBySpecialty() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Doctor> doctorPage = new PageImpl<>(List.of(testDoctor));
            when(doctorRepository.findBySpecialtyAndAcceptingPatientsTrue(
                    MedicalSpecialty.CARDIOLOGY, pageable)).thenReturn(doctorPage);

            // When
            Page<DoctorResponse> result = doctorService.getDoctorsBySpecialty("CARDIOLOGY", pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getSpecialty()).isEqualTo(MedicalSpecialty.CARDIOLOGY);

            verify(doctorRepository).findBySpecialtyAndAcceptingPatientsTrue(
                    MedicalSpecialty.CARDIOLOGY, pageable);
        }
    }

    @Nested
    @DisplayName("Update Doctor Profile Tests")
    class UpdateDoctorProfileTests {

        @Test
        @DisplayName("Should update doctor profile successfully")
        void shouldUpdateDoctorProfile() {
            // Given
            UpdateDoctorProfileRequest request = UpdateDoctorProfileRequest.builder()
                    .firstName("Jane")
                    .bio("Updated bio")
                    .acceptingPatients(false)
                    .build();

            when(doctorRepository.findByUserId(userId)).thenReturn(Optional.of(testDoctor));
            when(doctorRepository.save(any(Doctor.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            DoctorProfileResponse result = doctorService.updateDoctorProfile(userId, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Jane");
            assertThat(result.getBio()).isEqualTo("Updated bio");
            assertThat(result.isAcceptingPatients()).isFalse();

            verify(doctorRepository).findByUserId(userId);
            verify(doctorRepository).save(any(Doctor.class));
        }

        @Test
        @DisplayName("Should throw exception when doctor not found by user ID")
        void shouldThrowExceptionWhenDoctorNotFoundByUserId() {
            // Given
            UUID nonExistentUserId = UUID.randomUUID();
            UpdateDoctorProfileRequest request = UpdateDoctorProfileRequest.builder()
                    .firstName("Jane")
                    .build();

            when(doctorRepository.findByUserId(nonExistentUserId)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> doctorService.updateDoctorProfile(nonExistentUserId, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Doctor not found");

            verify(doctorRepository).findByUserId(nonExistentUserId);
            verify(doctorRepository, never()).save(any(Doctor.class));
        }
    }

    @Nested
    @DisplayName("Get All Specialties Tests")
    class GetAllSpecialtiesTests {

        @Test
        @DisplayName("Should return all medical specialties")
        void shouldReturnAllSpecialties() {
            // When
            List<SpecialtyResponse> result = doctorService.getAllSpecialties();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSizeGreaterThan(0);
            assertThat(result).anyMatch(s -> s.getCode().equals("CARDIOLOGY"));
            assertThat(result).anyMatch(s -> s.getDisplayName().equals("Cardiology"));
        }
    }
}
