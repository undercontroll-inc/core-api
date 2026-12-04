package com.undercontroll.application.dto.auth;

import com.undercontroll.application.dto.user.UserOutput;

public record AuthUserResult(String accessToken, String refreshToken, UserOutput user) {
}
