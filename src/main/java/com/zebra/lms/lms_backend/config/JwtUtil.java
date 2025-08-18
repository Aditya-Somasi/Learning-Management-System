package com.zebra.lms.lms_backend.config;

import java.util.Base64;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

    @Value("${lms.jwt.secret}")
    private String jwtSecret;

    @Value("${lms.jwt.expiration}")
    private long jwtExpiration; // in ms (e.g., 15 * 60 * 1000 for 15 min)

    @Value("${lms.jwt.refresh-expiration:604800000}") // default 7 days
    private long jwtRefreshExpiration;

    /**
     * ✅ Generate Access Token
     */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(SignatureAlgorithm.HS256, Base64.getDecoder().decode(jwtSecret))
                .compact();
    }

    /**
     * ✅ Generate Refresh Token
     */
    public String generateRefreshToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtRefreshExpiration))
                .signWith(SignatureAlgorithm.HS256, Base64.getDecoder().decode(jwtSecret))
                .compact();
    }

    /**
     * ✅ Extract username
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * ✅ Extract role
     */
    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    /**
     * ✅ Validate token (signature + expiry)
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * ✅ Parse claims
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(Base64.getDecoder().decode(jwtSecret))
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * ✅ Expose expiration config
     */
    public long getJwtExpiration() {
        return jwtExpiration;
    }

    public long getJwtRefreshExpiration() {
        return jwtRefreshExpiration;
    }
}
