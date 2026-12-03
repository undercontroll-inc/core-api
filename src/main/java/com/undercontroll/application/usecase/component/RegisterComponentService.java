package com.undercontroll.application.usecase.component;

import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.application.dto.component.RegisterComponentCommand;
import com.undercontroll.application.port.in.component.RegisterComponentUseCase;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.domain.exception.InvalidComponentCreationException;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.repository.ComponentPartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegisterComponentService implements RegisterComponentUseCase {

    private final ComponentPartRepository componentGateway;
    private final MetricsGateway metricsGateway;

    @Override
    @CacheEvict(value = {"components", "componentsByCategory", "componentsByName", "component"}, allEntries = true)
    public ComponentOutput execute(RegisterComponentCommand request) {
        validateCreate(request);

        ComponentPart component = ComponentPart.builder()
                .name(request.item())
                .description(request.description())
                .brand(request.brand())
                .price(request.price())
                .supplier(request.supplier())
                .category(request.category())
                .quantity(request.quantity() != null ? request.quantity() : 0L)
                .build();

        ComponentPart savedComponent = componentGateway.save(component);
        metricsGateway.increment(MetricName.COMPONENT_CREATED);
        log.info("Component created id={} name={}", savedComponent.getId(), savedComponent.getName());
        return ComponentOutput.from(savedComponent);
    }

    private void validateCreate(RegisterComponentCommand request) {
        if (request.item() == null || request.item().isEmpty() ||
            request.description() == null || request.description().isEmpty() ||
            request.brand() == null || request.brand().isEmpty() ||
            request.price() == null || request.price() <= 0 ||
            request.supplier() == null || request.supplier().isEmpty() ||
            request.category() == null || request.category().isEmpty()) {
            throw new InvalidComponentCreationException("Invalid data for the component creation");
        }
    }
}
