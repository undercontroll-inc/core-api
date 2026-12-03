package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.auth.UserType;

public interface RefreshTokenGateway {

    String createRefreshToken(Integer userId, String userEmail, UserType userType);

    RefreshTokenData consumeRefreshToken(String token);

    void revokeAllUserTokens(Integer userId);
}
