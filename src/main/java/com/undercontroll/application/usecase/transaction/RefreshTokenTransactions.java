package com.undercontroll.application.usecase.transaction;

import com.undercontroll.application.port.out.RefreshTokenData;
import com.undercontroll.application.port.out.RefreshTokenGateway;
import com.undercontroll.domain.model.auth.UserType;
import org.springframework.transaction.annotation.Transactional;

public class RefreshTokenTransactions implements RefreshTokenGateway {

    private final RefreshTokenGateway operations;

    public RefreshTokenTransactions(RefreshTokenGateway operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public String createRefreshToken(Integer userId, String userEmail, UserType userType, long sessionVersion) {
        return operations.createRefreshToken(userId, userEmail, userType, sessionVersion);
    }

    @Override
    @Transactional
    public RefreshTokenData consumeRefreshToken(String token) {
        return operations.consumeRefreshToken(token);
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(Integer userId) {
        operations.revokeAllUserTokens(userId);
    }
}
