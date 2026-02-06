package com.healo.module.auth.dto.response;

import com.healo.module.auth.entity.User.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO containing basic user information.
 * Used within AuthResponse.
 * 
 * Naming: {Concept}Info - for nested/lightweight DTOs
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {

    private UUID id;
    private String email;
    private UserRole role;
    private String firstName;
    private String lastName;
    private boolean verified;
}
