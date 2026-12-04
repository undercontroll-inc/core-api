package com.undercontroll.application.port.in.component;

import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.application.dto.component.UpdateComponentCommand;

public interface UpdateComponentUseCase {

    ComponentOutput execute(Integer componentId, UpdateComponentCommand input);

}
