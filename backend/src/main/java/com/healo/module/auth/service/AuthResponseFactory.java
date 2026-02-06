package com.healo.module.auth.service;

import com.healo.module.auth.dto.AuthDTOs.AuthResponse;
import com.healo.module.auth.dto.AuthDTOs.UserInfo;
import com.healo.module.auth.entity.RefreshToken;
import com.healo.module.auth.entity.User;
import com.healo.module.auth.repository.RefreshTokenRepository;
import com.healo.module.auth.service.UserProfileResolver.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Factory for creating AuthResponse objects.
 * Follows Factory Pattern to encapsulate the complex creation logic.
 * Single Responsibility: Only responsible for creating auth responses.
 */
@Component
@RequiredArgsConstructor
public class AuthResponseFactory {

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Creates a complete AuthResponse with tokens and user info.
     *
     * @param user The authenticated user
     * @param profile The user's profile information
     * @return Complete AuthResponse with access and refresh tokens
     */
    public AuthResponse create(User user, UserProfile profile) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = jwtService.generateRefreshToken();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenValue)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpiration() / 1000))
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration() / 1000)
                .user(createUserInfo(user, profile))
                .build();
    }

    private UserInfo createUserInfo(User user, UserProfile profile) {
        return UserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .firstName(profile.firstName())
                .lastName(profile.lastName())
                .verified(user.isVerified())
                .build();
    }
}
