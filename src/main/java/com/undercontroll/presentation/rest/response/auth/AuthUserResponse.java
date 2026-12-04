package com.undercontroll.presentation.rest.response.auth;

import com.undercontroll.presentation.rest.response.user.UserDto;

public record AuthUserResponse(
        String accessToken,
        String refreshToken,
        UserDto user
) {
}
