package com.undercontroll.application.port.in.auth;

import com.undercontroll.application.dto.auth.AuthUserCommand;
import com.undercontroll.application.dto.auth.AuthUserResult;

public interface AuthUserUseCase {

    AuthUserResult execute(AuthUserCommand input);

}
