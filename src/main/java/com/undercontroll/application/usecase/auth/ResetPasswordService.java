package com.undercontroll.application.usecase.auth;

import com.undercontroll.application.dto.auth.ResetPasswordCommand;
import com.undercontroll.application.port.in.auth.ResetPasswordUseCase;
import com.undercontroll.application.port.out.PasswordHashGateway;
import com.undercontroll.application.usecase.user.UserAccessPolicy;
import com.undercontroll.domain.exception.InvalidPasswordResetException;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResetPasswordService implements ResetPasswordUseCase {
    private final UserRepository users;
    private final UserAccessPolicy access;
    private final PasswordHashGateway passwords;

    @Override
    @Transactional
    public void execute(Integer userId, ResetPasswordCommand request) {
        access.requireOwner(userId);
        var user = users.findByIdForUpdate(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        if (!Boolean.TRUE.equals(user.getInFirstLogin()) && (request.currentPassword() == null
                || !passwords.matches(request.currentPassword(), user.getPassword()))) {
            throw new InvalidPasswordResetException("Current password is incorrect");
        }

        String password = request.newPassword();
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.chars().noneMatch(c -> c >= 'A' && c <= 'Z')
                || password.chars().noneMatch(c -> c >= 'a' && c <= 'z')
                || password.chars().noneMatch(c -> c >= '0' && c <= '9')) {
            throw new InvalidPasswordResetException("Use at least eight characters with uppercase, lowercase and a digit (maximum 72 bytes)");
        }
        if (passwords.matches(password, user.getPassword())) {
            throw new InvalidPasswordResetException("Choose a different password");
        }
        user.setPassword(passwords.encode(password));
        user.setInFirstLogin(false);
        user.invalidateSessions();
        users.save(user);
    }
}
