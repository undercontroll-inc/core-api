package com.undercontroll.domain.model;

import java.time.Instant;

public class RefreshToken {
    private Long id;
    private String token;
    private Integer userId;
    private String userEmail;
    private String userRole;
    private Instant expiresAt;
    private boolean revoked;
    private long sessionVersion;

    public static RefreshTokenBuilder builder() {
        return new RefreshTokenBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public String getToken() {
        return this.token;
    }

    public Integer getUserId() {
        return this.userId;
    }

    public String getUserEmail() {
        return this.userEmail;
    }

    public String getUserRole() {
        return this.userRole;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public long sessionVersion() {
        return sessionVersion;
    }

    public boolean isRevoked() {
        return this.revoked;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    public void setUserId(final Integer userId) {
        this.userId = userId;
    }

    public void setUserEmail(final String userEmail) {
        this.userEmail = userEmail;
    }

    public void setUserRole(final String userRole) {
        this.userRole = userRole;
    }

    public void setExpiresAt(final Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setRevoked(final boolean revoked) {
        this.revoked = revoked;
    }

    public RefreshToken(final Long id, final String token, final Integer userId, final String userEmail, final String userRole, final Instant expiresAt, final boolean revoked, final long sessionVersion) {
        this.sessionVersion = sessionVersion;
        this.id = id;
        this.token = token;
        this.userId = userId;
        this.userEmail = userEmail;
        this.userRole = userRole;
        this.expiresAt = expiresAt;
        this.revoked = revoked;
    }

    public RefreshToken() {
    }
}
