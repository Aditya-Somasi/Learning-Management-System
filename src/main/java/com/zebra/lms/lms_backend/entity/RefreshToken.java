package com.zebra.lms.lms_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens", indexes = {
        @Index(name = "idx_refresh_username", columnList = "username"),
        @Index(name = "idx_refresh_token", columnList = "refresh_token")
})
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // username (not user id) so we avoid join in filter; change if you prefer user FK
    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "refresh_token", nullable = false, unique = true, length = 512)
    private String refreshToken;

    // store the currently active access token (so single-session is enforced across nodes)
    @Column(name = "access_token", length = 512)
    private String accessToken;

    // expiry of refresh token
    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked = false;

    // convenience
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }
}
