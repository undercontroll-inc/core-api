package com.undercontroll.application.port.in.auth;



public interface RefreshTokenUseCase {

    Output execute(String refreshToken);

    record Output(String accessToken, String refreshToken) {
    }
}
