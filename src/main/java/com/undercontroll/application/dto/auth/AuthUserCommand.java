package com.undercontroll.application.dto.auth;

import com.undercontroll.domain.model.auth.AuthProvider;

public record AuthUserCommand(AuthProvider provider, String email, String password, String token) {
}
