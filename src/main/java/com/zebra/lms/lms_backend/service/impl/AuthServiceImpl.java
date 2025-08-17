package com.zebra.lms.lms_backend.service.impl;

import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.security.Key;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.zebra.lms.lms_backend.entity.User;
import com.zebra.lms.lms_backend.repository.UserRepository;
import com.zebra.lms.lms_backend.service.AuthService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Inject values from application.properties
    @Value("${lms.jwt.secret}")
    private String jwtSecret;

    @Value("${lms.jwt.expiration}")
    private long jwtExpiration;

    // In-memory store for active sessions (username -> token)
    private final Map<String, String> activeSessions = new ConcurrentHashMap<>();

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        // Generate signing key
        Key key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtSecret));

        // Generate JWT
        String token = Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole().name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        // Enforce single active session (invalidate old)
        activeSessions.put(user.getUsername(), token);

        return token;
    }

    @Override
    public void logout(String token) {
        // Generate signing key
        Key key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtSecret));

        // Parse token to get username
        String username = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();

        activeSessions.remove(username);
    }

    // Helper method: check if token is still valid (single-session enforcement)
    public boolean isTokenValid(String username, String token) {
        return token.equals(activeSessions.get(username));
    }

    @Override
    public String getUserRole(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getRole().name();
    }

}
