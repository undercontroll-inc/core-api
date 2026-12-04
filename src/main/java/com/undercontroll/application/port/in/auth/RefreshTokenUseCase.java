package com.undercontroll.application.port.in.auth;

import com.undercontroll.application.dto.auth.RefreshTokenResult;

public interface RefreshTokenUseCase {

    RefreshTokenResult execute(String refreshToken);

}
