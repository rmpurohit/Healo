package com.healo.module.laboratory.dto;

import com.healo.module.laboratory.entity.Laboratory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

public class LaboratoryDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LaboratoryResponse {
        private UUID id;
        private String name;
        private String phone;
        private String address;
        private String description;

        public static LaboratoryResponse fromEntity(Laboratory laboratory) {
            return LaboratoryResponse.builder()
                    .id(laboratory.getId())
                    .name(laboratory.getName())
                    .phone(laboratory.getPhone())
                    .address(laboratory.getAddress())
                    .description(laboratory.getDescription())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LaboratoryProfileResponse {
        private UUID id;
        private String email;
        private String name;
        private String licenseNumber;
        private String phone;
        private String address;
        private String description;
        private boolean active;

        public static LaboratoryProfileResponse fromEntity(Laboratory laboratory) {
            return LaboratoryProfileResponse.builder()
                    .id(laboratory.getId())
                    .email(laboratory.getUser().getEmail())
                    .name(laboratory.getName())
                    .licenseNumber(laboratory.getLicenseNumber())
                    .phone(laboratory.getPhone())
                    .address(laboratory.getAddress())
                    .description(laboratory.getDescription())
                    .active(laboratory.isActive())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateLaboratoryProfileRequest {
        private String name;
        private String phone;
        private String address;
        private String description;
    }
}
