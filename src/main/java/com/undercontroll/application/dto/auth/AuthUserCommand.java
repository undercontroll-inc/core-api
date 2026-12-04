package com.undercontroll.application.dto.auth;

import com.undercontroll.application.dto.auth.AuthProvider;

public record AuthUserCommand(AuthProvider provider, String email, String password, String token) {
}
