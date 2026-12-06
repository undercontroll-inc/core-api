package com.undercontroll.application.usecase.user;

import com.undercontroll.application.dto.user.UpdateUserCommand;
import com.undercontroll.application.port.in.user.UpdateUserUseCase;
import com.undercontroll.application.port.out.CurrentUserAdminGateway;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.exception.UserAccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateUserService implements UpdateUserUseCase {

    private final UserRepository userGateway;
    private final UserAccessPolicy access;
    private final CurrentUserAdminGateway administrator;

    @Override
    @Transactional
    public void execute(Integer userId, UpdateUserCommand request) {
        access.requireOwnerOrAdministrator(userId);
        Optional<User> user = userGateway.findByIdForUpdate(userId);

        if (user.isEmpty()) {
            throw new UserNotFoundException("Could not find the user to update with id: %d".formatted(userId));
        }

        User userFound = user.get();

        if ((request.password() != null && !request.password().isBlank()) || request.inFirstLogin() != null
                || (request.userType() != null && request.userType().toDomain() != userFound.getUserType())) {
            throw new InvalidUserException("Use the dedicated operation to change credentials or role");
        }
        if (request.alreadyRecurrent() != null && !administrator.isAdministrator()) {
            throw new UserAccessDeniedException();
        }
        if (request.name() != null) {
            userFound.setName(request.name());
        }
        if (request.lastName() != null) {
            userFound.setLastName(request.lastName());
        }
        if (request.address() != null) {
            userFound.setAddress(request.address());
        }
        if (request.cpf() != null) {
            userFound.setCpf(request.cpf());
        }
        if (request.hasWhatsApp() != null) {
            userFound.setHasWhatsApp(request.hasWhatsApp());
        }
        if (request.CEP() != null) {
            userFound.setCEP(request.CEP());
        }
        if (request.alreadyRecurrent() != null) {
            userFound.setAlreadyRecurrent(request.alreadyRecurrent());
        }
        if (request.phone() != null) {
            userFound.setPhone(request.phone());
        }
        if (request.avatarUrl() != null) {
            userFound.setAvatarUrl(request.avatarUrl());
        }

        userGateway.save(userFound);
    }
}
