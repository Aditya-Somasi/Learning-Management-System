package com.zebra.lms.lms_backend.controller;

import com.zebra.lms.lms_backend.dto.LoginRequestDto;
import com.zebra.lms.lms_backend.dto.LoginResponseDto;
import com.zebra.lms.lms_backend.dto.RegisterRequestDto;
import com.zebra.lms.lms_backend.dto.UserDto;
import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody RegisterRequestDto request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(User.Role.USER); // default role USER

        User savedUser = authService.register(user);

        return ResponseEntity.ok(new UserDto(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                null, // password should not be returned
                savedUser.getRole().name()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        String role = authService.getUserRole(request.getUsername());
        return ResponseEntity.ok(new LoginResponseDto(token, request.getUsername(), role));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String token) {
        token = token.replace("Bearer ", "");
        authService.logout(token);
        return ResponseEntity.ok("Logged out successfully");
    }
}
