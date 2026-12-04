package com.undercontroll.application.usecase.component;

import com.undercontroll.application.port.in.component.GetComponentByIdUseCase;
import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.domain.repository.ComponentPartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetComponentByIdService implements GetComponentByIdUseCase {

    private final ComponentPartRepository componentGateway;

    @Override
    public Optional<ComponentOutput> execute(Integer componentId) {
        return componentGateway.findById(componentId)
                .map(ComponentOutput::from);
    }
}
