package com.undercontroll.application.port.in.user;

import com.undercontroll.application.dto.user.UpdateUserCommand;

public interface UpdateUserUseCase {

    void execute(Integer userId, UpdateUserCommand input);

}
