package com.jobportal.auth.service.impl;

import com.jobportal.auth.client.UserServiceClient;
import com.jobportal.auth.dto.LoginRequest;
import com.jobportal.auth.dto.LoginResponse;
import com.jobportal.auth.dto.UserCredentials;
import com.jobportal.auth.entity.BlacklistedToken;
import com.jobportal.auth.entity.RefreshToken;
import com.jobportal.auth.repository.BlacklistedTokenRepository;
import com.jobportal.auth.repository.RefreshTokenRepository;
import com.jobportal.auth.service.AuthService;
import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.UnauthorizedException;
import com.jobportal.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserServiceClient userServiceClient;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;

    @Value("${jwt.refresh-expiration:604800000}") // 7 days
    private Long refreshExpiration;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // Fetch user credentials from User Service
        UserCredentials user = userServiceClient.getUserCredentials(request.getEmail());

        if (user == null) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // Check account status
        if (!"ACTIVE".equals(user.getAccountStatus())) {
            throw new UnauthorizedException("Account is not active");
        }

        // Generate tokens
        String accessToken = jwtUtil.generateToken(user.getUserId(), user.getRole());
        String refreshToken = generateRefreshToken(UUID.fromString(user.getUserId()));

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour
                .userId(user.getUserId())
                .role(user.getRole())
                .build();
    }

    @Override
    @Transactional
    public LoginResponse refreshToken(String refreshToken) {
        String tokenHash = hashToken(refreshToken);

        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (storedToken.getRevoked()) {
            throw new UnauthorizedException("Refresh token has been revoked");
        }

        if (storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token has expired");
        }

        // Fetch user from User Service to get latest role
        UserCredentials user = userServiceClient.getUserCredentials(storedToken.getUserId().toString());

        String newAccessToken = jwtUtil.generateToken(user.getUserId(), user.getRole());
        String newRefreshToken = generateRefreshToken(storedToken.getUserId());

        // Revoke old refresh token
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L)
                .userId(user.getUserId())
                .role(user.getRole())
                .build();
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        String tokenHash = hashToken(refreshToken);

        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        // Blacklist the refresh token
        BlacklistedToken blacklistedToken = BlacklistedToken.builder()
                .tokenHash(tokenHash)
                .expiresAt(storedToken.getExpiresAt())
                .build();
        blacklistedTokenRepository.save(blacklistedToken);
    }

    @Override
    public Boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    private String generateRefreshToken(UUID userId) {
        String token = UUID.randomUUID().toString() + "-" + UUID.randomUUID().toString();
        String tokenHash = hashToken(token);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .tokenHash(tokenHash)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshExpiration / 1000))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        return token;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing token", e);
        }
    }
}
