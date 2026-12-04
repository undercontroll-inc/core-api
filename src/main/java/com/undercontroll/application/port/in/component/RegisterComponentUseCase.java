package com.undercontroll.application.port.in.component;

import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.application.dto.component.RegisterComponentCommand;

public interface RegisterComponentUseCase {

    ComponentOutput execute(RegisterComponentCommand input);

}
