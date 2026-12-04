package com.undercontroll.application.port.in.user;

import com.undercontroll.application.dto.user.CreateUserCommand;
import com.undercontroll.application.dto.user.CreateUserResult;

public interface CreateUserUseCase {

    CreateUserResult execute(CreateUserCommand input);

}
