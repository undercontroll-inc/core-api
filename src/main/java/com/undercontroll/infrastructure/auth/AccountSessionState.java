package com.undercontroll.infrastructure.auth;

import com.undercontroll.domain.model.auth.UserType;

public record AccountSessionState(UserType role, Boolean firstLogin, long version) {
}
