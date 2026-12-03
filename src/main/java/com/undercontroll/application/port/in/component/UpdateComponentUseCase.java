package com.undercontroll.application.port.in.component;

import com.undercontroll.application.dto.component.ComponentOutput;

public interface UpdateComponentUseCase {

    ComponentOutput execute(Integer componentId, Input input);

    record Input(
            String item,
            String description,
            String brand,
            Double price,
            String supplier,
            String category
    ) {
    }
}
