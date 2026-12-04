package com.undercontroll.application.usecase.auth;

import com.undercontroll.application.dto.auth.AuthUserCommand;
import com.undercontroll.application.dto.auth.AuthUserResult;
import com.undercontroll.application.dto.user.UserOutput;
import com.undercontroll.application.port.in.auth.AuthUserUseCase;
import com.undercontroll.application.port.out.GoogleAuthGateway;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.PasswordHashGateway;
import com.undercontroll.application.port.out.RefreshTokenGateway;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.domain.exception.InvalidAuthException;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthUserService implements AuthUserUseCase {

    private final UserRepository userGateway;
    private final PasswordHashGateway passwordEncoder;
    private final TokenGateway tokenGateway;
    private final RefreshTokenGateway refreshTokenGateway;
    private final MetricsGateway metricsGateway;
    private final GoogleAuthGateway googleAuthGateway;

    @Override
    public AuthUserResult execute(AuthUserCommand request) {
        Optional<User> userFound = userGateway.findByEmail(request.email());
        if (userFound.isEmpty()) {
            return fail();
        }

        User user = userFound.get();
        if (request.provider() == null || !isAuthenticated(request, user)) {
            return fail();
        }

        String accessToken = tokenGateway.generateToken(String.valueOf(user.getId()), user.getUserType(), user.getSessionVersion());
        String refreshToken = refreshTokenGateway.createRefreshToken(user.getId(), user.getEmail(), user.getUserType(), user.getSessionVersion());
        metricsGateway.increment(MetricName.LOGIN_SUCCESS);
        log.info("Login succeeded userId={} provider={}", user.getId(), request.provider());
        return new AuthUserResult(accessToken, refreshToken, UserOutput.forLogin(user));
    }

    private boolean isAuthenticated(AuthUserCommand request, User user) {
        return switch (request.provider()) {
            case PASSWORD -> request.password() != null
                    && !request.password().isBlank()
                    && passwordEncoder.matches(request.password(), user.getPassword());
            case GOOGLE -> request.token() != null
                    && !request.token().isBlank()
                    && googleAuthGateway.verify(request.token(), request.email());
        };
    }

    private AuthUserResult fail() {
        metricsGateway.increment(MetricName.LOGIN_FAILED);
        log.warn("Login failed");
        throw new InvalidAuthException("Email or password is invalid");
    }
}
