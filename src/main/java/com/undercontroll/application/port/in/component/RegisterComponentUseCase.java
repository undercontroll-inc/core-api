package com.undercontroll.application.port.in.component;

import com.undercontroll.application.dto.component.ComponentOutput;

public interface RegisterComponentUseCase {

    ComponentOutput execute(Input input);

    record Input(
            String item,
            String description,
            String brand,
            String category,
            Integer quantity,
            Double price,
            String supplier
    ) {
    }
}
