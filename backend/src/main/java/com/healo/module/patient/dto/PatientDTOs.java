package com.healo.module.patient.dto;

import com.healo.module.patient.entity.Patient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

public class PatientDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientResponse {
        private UUID id;
        private String firstName;
        private String lastName;
        private String fullName;
        private LocalDate dateOfBirth;
        private String phone;

        public static PatientResponse fromEntity(Patient patient) {
            return PatientResponse.builder()
                    .id(patient.getId())
                    .firstName(patient.getFirstName())
                    .lastName(patient.getLastName())
                    .fullName(patient.getFullName())
                    .dateOfBirth(patient.getDateOfBirth())
                    .phone(patient.getPhone())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientProfileResponse {
        private UUID id;
        private String email;
        private String firstName;
        private String lastName;
        private LocalDate dateOfBirth;
        private String phone;
        private String address;
        private String insuranceProvider;
        private String insuranceNumber;
        private String emergencyContactName;
        private String emergencyContactPhone;

        public static PatientProfileResponse fromEntity(Patient patient) {
            return PatientProfileResponse.builder()
                    .id(patient.getId())
                    .email(patient.getUser().getEmail())
                    .firstName(patient.getFirstName())
                    .lastName(patient.getLastName())
                    .dateOfBirth(patient.getDateOfBirth())
                    .phone(patient.getPhone())
                    .address(patient.getAddress())
                    .insuranceProvider(patient.getInsuranceProvider())
                    .insuranceNumber(patient.getInsuranceNumber())
                    .emergencyContactName(patient.getEmergencyContactName())
                    .emergencyContactPhone(patient.getEmergencyContactPhone())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdatePatientProfileRequest {
        private String firstName;
        private String lastName;
        private String dateOfBirth;
        private String phone;
        private String address;
        private String insuranceProvider;
        private String insuranceNumber;
        private String emergencyContactName;
        private String emergencyContactPhone;
    }
}
