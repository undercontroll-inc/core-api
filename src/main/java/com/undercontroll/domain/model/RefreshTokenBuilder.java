package com.undercontroll.domain.model;

import java.time.Instant;

public final class RefreshTokenBuilder {
    private Long id;
    private String token;
    private Integer userId;
    private String userEmail;
    private String userRole;
    private Instant expiresAt;
    private boolean revoked;
    private long sessionVersion;

    RefreshTokenBuilder() {
    }

    public RefreshTokenBuilder id(final Long id) {
        this.id = id;
        return this;
    }

    public RefreshTokenBuilder token(final String token) {
        this.token = token;
        return this;
    }

    public RefreshTokenBuilder userId(final Integer userId) {
        this.userId = userId;
        return this;
    }

    public RefreshTokenBuilder userEmail(final String userEmail) {
        this.userEmail = userEmail;
        return this;
    }

    public RefreshTokenBuilder userRole(final String userRole) {
        this.userRole = userRole;
        return this;
    }

    public RefreshTokenBuilder expiresAt(final Instant expiresAt) {
        this.expiresAt = expiresAt;
        return this;
    }

    public RefreshTokenBuilder revoked(final boolean revoked) {
        this.revoked = revoked;
        return this;
    }

    public RefreshTokenBuilder sessionVersion(long sessionVersion) {
        this.sessionVersion = sessionVersion;
        return this;
    }

    public RefreshToken build() {
        return new RefreshToken(this.id, this.token, this.userId, this.userEmail, this.userRole, this.expiresAt, this.revoked, this.sessionVersion);
    }

    @Override
    public java.lang.String toString() {
        return "RefreshTokenBuilder(id=" + this.id + ", token=" + this.token + ", userId=" + this.userId + ", userEmail=" + this.userEmail + ", userRole=" + this.userRole + ", expiresAt=" + this.expiresAt + ", revoked=" + this.revoked + ")";
    }
}
