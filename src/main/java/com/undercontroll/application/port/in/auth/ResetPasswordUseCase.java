package com.undercontroll.application.port.in.auth;



public interface ResetPasswordUseCase {

    void execute(Integer userId, Input input, String token);

    record Input(String newPassword, boolean inFirstLogin) {
    }
}
