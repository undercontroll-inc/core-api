package com.undercontroll.application.usecase.user;

import com.undercontroll.application.port.in.user.GetUserUseCase;
import com.undercontroll.application.dto.user.UserOutput;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetUserService implements GetUserUseCase {

    private final UserRepository userGateway;

    @Override
    @Cacheable(value = "user", key = "#userId")
    public Optional<UserOutput> execute(Integer userId) {
        if (userId == null) {
            throw new InvalidUserException("User ID cannot be null");
        }

        return userGateway.findById(userId).map(UserOutput::from);
    }
}
