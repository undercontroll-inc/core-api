package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.auth.UserType;

public interface RefreshTokenGateway {

    String createRefreshToken(Integer userId, String userEmail, UserType userType, long sessionVersion);

    RefreshTokenData consumeRefreshToken(String token);

    void revokeAllUserTokens(Integer userId);
}
