package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.application.dto.auth.AccessTokenClaims;

public interface TokenGateway {

    String generateToken(String userId, UserType userType, long sessionVersion);

    AccessTokenClaims validateToken(String token);
}
