package com.healo.module.doctor.dto;

import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.entity.MedicalSpecialty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.util.UUID;

public class DoctorDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DoctorResponse {
        private UUID id;
        private String firstName;
        private String lastName;
        private String fullName;
        private MedicalSpecialty specialty;
        private String specialtyDisplayName;
        private String phone;
        private String bio;
        private String profileImageUrl;
        private boolean acceptingPatients;
        private DayOfWeek dayOff;

        public static DoctorResponse fromEntity(Doctor doctor) {
            return DoctorResponse.builder()
                    .id(doctor.getId())
                    .firstName(doctor.getFirstName())
                    .lastName(doctor.getLastName())
                    .fullName(doctor.getFullName())
                    .specialty(doctor.getSpecialty())
                    .specialtyDisplayName(doctor.getSpecialty().getDisplayName())
                    .phone(doctor.getPhone())
                    .bio(doctor.getBio())
                    .profileImageUrl(doctor.getProfileImageUrl())
                    .acceptingPatients(doctor.isAcceptingPatients())
                    .dayOff(doctor.getDayOff())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DoctorProfileResponse {
        private UUID id;
        private String email;
        private String firstName;
        private String lastName;
        private MedicalSpecialty specialty;
        private String specialtyDisplayName;
        private String licenseNumber;
        private String phone;
        private String bio;
        private String profileImageUrl;
        private boolean acceptingPatients;
        private DayOfWeek dayOff;

        public static DoctorProfileResponse fromEntity(Doctor doctor) {
            return DoctorProfileResponse.builder()
                    .id(doctor.getId())
                    .email(doctor.getUser().getEmail())
                    .firstName(doctor.getFirstName())
                    .lastName(doctor.getLastName())
                    .specialty(doctor.getSpecialty())
                    .specialtyDisplayName(doctor.getSpecialty().getDisplayName())
                    .licenseNumber(doctor.getLicenseNumber())
                    .phone(doctor.getPhone())
                    .bio(doctor.getBio())
                    .profileImageUrl(doctor.getProfileImageUrl())
                    .acceptingPatients(doctor.isAcceptingPatients())
                    .dayOff(doctor.getDayOff())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateDoctorProfileRequest {
        private String firstName;
        private String lastName;
        private String phone;
        private String bio;
        private Boolean acceptingPatients;
        private DayOfWeek dayOff;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SpecialtyResponse {
        private String code;
        private String displayName;
        private String germanName;

        public static SpecialtyResponse fromEnum(MedicalSpecialty specialty) {
            return SpecialtyResponse.builder()
                    .code(specialty.name())
                    .displayName(specialty.getDisplayName())
                    .germanName(specialty.getGermanName())
                    .build();
        }
    }
}
