package com.undercontroll.application.port.in.user;

import java.util.Optional;
import com.undercontroll.application.dto.user.UserOutput;

public interface GetUserUseCase {
    Optional<UserOutput> execute(Integer userId);
}
