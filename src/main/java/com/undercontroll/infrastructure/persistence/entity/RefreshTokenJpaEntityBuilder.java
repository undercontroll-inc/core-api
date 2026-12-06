package com.undercontroll.infrastructure.persistence.entity;

import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class RefreshTokenJpaEntityBuilder {
    private Long id;
    private String token;
    private Integer userId;
    private String userEmail;
    private String userRole;
    private Instant expiresAt;
    private boolean revoked;
    private long sessionVersion;

    RefreshTokenJpaEntityBuilder() {}

    public RefreshTokenJpaEntity build() {
        return new RefreshTokenJpaEntity(
                id,
                token,
                userId,
                userEmail,
                userRole,
                expiresAt,
                revoked,
                sessionVersion);
    }
}
