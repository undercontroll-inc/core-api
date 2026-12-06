package com.undercontroll.application.usecase.user;

import com.undercontroll.application.port.in.user.GetUserUseCase;
import com.undercontroll.application.dto.user.UserOutput;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetUserService implements GetUserUseCase {

    private final UserAccessPolicy access;
    private final UserRepository userGateway;

    @Override
    public Optional<UserOutput> execute(Integer userId) {
        if (userId == null) {
            throw new InvalidUserException("User ID cannot be null");
        }

        access.requireOwnerOrAdministrator(userId);
        return userGateway.findById(userId).map(UserOutput::from);
    }
}
