package com.undercontroll.application.port.in.auth;

import com.undercontroll.domain.model.auth.AuthProvider;
import com.undercontroll.application.dto.user.UserOutput;

public interface AuthUserUseCase {

    Output execute(Input input);

    record Input(AuthProvider provider, String email, String password, String token) {
    }

    record Output(String accessToken, String refreshToken, UserOutput user) {
    }
}
