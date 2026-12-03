package com.undercontroll.application.port.in.auth;

import com.undercontroll.domain.model.auth.PasswordEventType;
import com.undercontroll.domain.model.PasswordEvent;

public interface CreatePasswordEventUseCase {

    PasswordEvent execute(Input input);

    record Input(PasswordEventType type, String agent, String userPhone, String value) {
    }
}
