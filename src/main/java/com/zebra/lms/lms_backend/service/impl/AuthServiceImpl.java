package com.zebra.lms.lms_backend.service.impl;

import com.zebra.lms.lms_backend.config.JwtUtil;
import com.zebra.lms.lms_backend.entity.RefreshToken;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.BadRequestException;
import com.zebra.lms.lms_backend.exception.ResourceNotFoundException;
import com.zebra.lms.lms_backend.exception.UnauthorizedException;
import com.zebra.lms.lms_backend.repository.RefreshTokenRepository;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserRepository userRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BadRequestException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        String accessToken = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        // Save token in DB
        RefreshToken rt = refreshTokenRepository.findByUsername(username)
                .orElse(new RefreshToken());
        rt.setUsername(username);
        rt.setAccessToken(accessToken);
        rt.setCreatedAt(Instant.now());
        rt.setExpiresAt(Instant.now().plusMillis(jwtUtil.getJwtExpiration()));
        rt.setRevoked(false);

        refreshTokenRepository.save(rt);

        return accessToken;
    }

    public Map<String, String> loginWithTokens(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        String accessToken = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        RefreshToken rt = refreshTokenRepository.findByUsername(username)
                .orElse(new RefreshToken());
        rt.setUsername(username);
        rt.setAccessToken(accessToken);
        rt.setRefreshToken(refreshToken);
        rt.setCreatedAt(Instant.now());
        rt.setExpiresAt(Instant.now().plusSeconds(7 * 24 * 3600)); // 7 days
        rt.setRevoked(false);

        refreshTokenRepository.save(rt);

        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "role", user.getRole().name());
    }

    @Override
    public void logout(String token) {
        String username = jwtUtil.extractUsername(token);
        refreshTokenRepository.findByUsername(username).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Override
    public String getUserRole(String username) {
        return userRepository.findByUsername(username)
                .map(u -> u.getRole().name())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public boolean isTokenValid(String username, String token) {
        return refreshTokenRepository.findByUsername(username)
                .map(rt -> !rt.isRevoked() && !rt.isExpired() && token.equals(rt.getAccessToken()) && jwtUtil.validateToken(token))
                .orElse(false);
    }

    public String refreshAccessToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token");
        }

        RefreshToken rt = refreshTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token not found"));

        if (rt.isRevoked() || rt.isExpired()) {
            throw new UnauthorizedException("Refresh token no longer valid");
        }

        User user = userRepository.findByUsername(rt.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String newAccessToken = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        rt.setAccessToken(newAccessToken);
        rt.setCreatedAt(Instant.now());
        rt.setExpiresAt(Instant.now().plusMillis(jwtUtil.getJwtExpiration()));

        refreshTokenRepository.save(rt);

        return newAccessToken;
    }

    public String extractUsernameFromToken(String token) {
        return jwtUtil.extractUsername(token);
    }
}
