package com.undercontroll.application.port.out;

import java.time.Instant;

public record RefreshTokenData(
        String token,
        Integer userId,
        String userEmail,
        String userRole,
        Instant expiresAt,
        long sessionVersion
) {}
