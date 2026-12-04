package com.undercontroll.application.usecase.auth;

import com.undercontroll.application.dto.auth.RefreshTokenResult;
import com.undercontroll.application.port.in.auth.RefreshTokenUseCase;
import com.undercontroll.application.port.out.RefreshTokenData;
import com.undercontroll.application.port.out.RefreshTokenGateway;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.domain.exception.InvalidTokenException;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService implements RefreshTokenUseCase {

    private final RefreshTokenGateway refreshTokenGateway;
    private final UserRepository users;
    private final TokenGateway tokenGateway;

    @Override
    @Transactional
    public RefreshTokenResult execute(String refreshToken) {
        RefreshTokenData data = refreshTokenGateway.consumeRefreshToken(refreshToken);

        var user = users.findById(data.userId()).orElseThrow(() -> new InvalidTokenException("Invalid session"));
        if (user.getSessionVersion() != data.sessionVersion() || !user.getUserType().name().equals(data.userRole())) {
            throw new InvalidTokenException("Invalid session");
        }
        UserType userType = user.getUserType();

        String newRefreshToken = refreshTokenGateway.createRefreshToken(
                data.userId(), user.getEmail(), userType, data.sessionVersion()
        );

        String newAccessToken = tokenGateway.generateToken(String.valueOf(data.userId()), userType, data.sessionVersion());
        log.info("Refresh token rotated userId={}", data.userId());
        return new RefreshTokenResult(newAccessToken, newRefreshToken);
    }
}
