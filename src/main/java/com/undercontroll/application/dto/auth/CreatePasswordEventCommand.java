package com.undercontroll.application.dto.auth;

import com.undercontroll.domain.model.auth.PasswordEventType;

public record CreatePasswordEventCommand(PasswordEventType type, String agent, String userPhone, String value) {
}
