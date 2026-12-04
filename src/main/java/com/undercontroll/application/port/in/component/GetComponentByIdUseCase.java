package com.undercontroll.application.port.in.component;

import java.util.Optional;
import com.undercontroll.application.dto.component.ComponentOutput;

public interface GetComponentByIdUseCase {
    Optional<ComponentOutput> execute(Integer componentId);
}
