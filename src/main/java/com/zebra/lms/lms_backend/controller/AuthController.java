package com.zebra.lms.lms_backend.controller;

import com.zebra.lms.lms_backend.dto.LoginDto;
import com.zebra.lms.lms_backend.dto.LoginResponseDto;
import com.zebra.lms.lms_backend.dto.RegisterRequestDto;
import com.zebra.lms.lms_backend.dto.UserDto;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.exception.BadRequestException;
import com.zebra.lms.lms_backend.service.impl.AuthServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthServiceImpl authService;

    public AuthController(AuthServiceImpl authService) {
        this.authService = authService;
    }

    // ----------------- Register -----------------
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody RegisterRequestDto request) {
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword()) // password encoded inside AuthServiceImpl
                .role(User.Role.USER)
                .build();

        User savedUser = authService.register(user);

        return ResponseEntity.ok(new UserDto(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                null,
                savedUser.getRole().name()));
    }

    // ----------------- Login -----------------
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginDto request) {
        Map<String, String> tokens = authService.loginWithTokens(request.getUsername(), request.getPassword());

        return ResponseEntity.ok(new LoginResponseDto(
                tokens.get("accessToken"),
                request.getUsername(),
                tokens.get("role"),
                tokens.get("refreshToken")));
    }

    // ----------------- Refresh Access Token -----------------
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(@RequestHeader("Authorization") String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BadRequestException("Refresh token missing in Authorization header");
        }

        String refreshToken = header.substring(7);
        String newAccessToken = authService.refreshAccessToken(refreshToken);
        String username = authService.extractUsernameFromToken(refreshToken);
        String role = authService.getUserRole(username);

        return ResponseEntity.ok(new LoginResponseDto(
                newAccessToken,
                username,
                role,
                refreshToken // still valid
        ));
    }

    // ----------------- Logout -----------------
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String header) {
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            authService.logout(token);
        }
        return ResponseEntity.ok("Logged out successfully");
    }
}
