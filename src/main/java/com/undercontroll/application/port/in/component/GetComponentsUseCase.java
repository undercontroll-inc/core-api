package com.undercontroll.application.port.in.component;

import java.util.List;
import com.undercontroll.application.dto.component.ComponentOutput;

public interface GetComponentsUseCase {
    List<ComponentOutput> execute(String category, String name);
}
