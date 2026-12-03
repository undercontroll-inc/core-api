package com.undercontroll.application.port.in.auth;

import com.undercontroll.application.dto.auth.ResetPasswordCommand;

public interface ResetPasswordUseCase {

    void execute(Integer userId, ResetPasswordCommand input, String token);

}
