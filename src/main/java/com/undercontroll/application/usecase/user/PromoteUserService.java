package com.undercontroll.application.usecase.user;

import org.springframework.transaction.support.TransactionSynchronizationManager;

import org.springframework.transaction.support.TransactionSynchronization;

import com.undercontroll.application.port.in.user.PromoteUserUseCase;
import com.undercontroll.application.port.out.CurrentUserAdminGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.application.port.out.PasswordHashGateway;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.exception.UserAccessDeniedException;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromoteUserService implements PromoteUserUseCase {
    private final UserRepository users;
    private final CurrentUserAdminGateway administrator;
    private final CurrentUserIdGateway currentUser;
    private final PasswordHashGateway passwords;

    @Override
    @Transactional
    public void execute(Integer userId) {
        if (!administrator.isAdministrator()) {
            throw new UserAccessDeniedException();
        }
        int actor = currentUser.require();
        var user = users.findByIdForUpdate(userId).orElseThrow(() -> new UserNotFoundException("User not found"));
        if (user.getUserType() == UserType.ADMINISTRATOR) {
            log.info("Administrative grant actor={} target={} result=already_granted", actor, userId);
            return;
        }
        if (Boolean.TRUE.equals(user.getInFirstLogin()) || (user.getPhone() != null
                && passwords.matches(user.getPhone(), user.getPassword()))) {
            log.info("Administrative grant actor={} target={} result=password_change_required", actor, userId);
            throw new InvalidUserException("The user must change their initial password before promotion");
        }
        user.setUserType(UserType.ADMINISTRATOR);
        user.invalidateSessions();
        users.save(user);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info("Administrative grant actor={} target={} result=granted", actor, userId);
            }
        });
    }
}
