package com.undercontroll.application.port.in.auth;

import com.undercontroll.application.dto.auth.CreatePasswordEventCommand;
import com.undercontroll.domain.model.PasswordEvent;

public interface CreatePasswordEventUseCase {

    PasswordEvent execute(CreatePasswordEventCommand input);

}
