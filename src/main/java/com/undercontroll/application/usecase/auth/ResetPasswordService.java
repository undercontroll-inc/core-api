package com.undercontroll.application.usecase.auth;

import com.undercontroll.application.dto.auth.ResetPasswordCommand;
import com.undercontroll.application.port.in.auth.ResetPasswordUseCase;
import com.undercontroll.domain.exception.InvalidPasswordResetException;
import com.undercontroll.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResetPasswordService implements ResetPasswordUseCase {

    private final UserRepository userGateway;

    @Override
    public void execute(Integer userId, ResetPasswordCommand request, String token) {
        log.info("Resetting password for user {}", userId);

        if (userId == null || userId <= 0) {
            throw new InvalidPasswordResetException("Invalid user ID");
        }

        if (request.newPassword() == null || request.newPassword().isEmpty()) {
            throw new InvalidPasswordResetException("Password cannot be empty");
        }

        if (token == null || token.isEmpty()) {
            throw new InvalidPasswordResetException("Token cannot be empty");
        }
    }
}
