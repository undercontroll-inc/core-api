package com.undercontroll.application.usecase.component;

import com.undercontroll.application.dto.component.ComponentOutput;
import com.undercontroll.application.dto.component.UpdateComponentCommand;
import com.undercontroll.application.port.in.component.UpdateComponentUseCase;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.domain.exception.ComponentNotFoundException;
import com.undercontroll.domain.exception.InvalidUpdateComponentException;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.repository.ComponentPartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateComponentService implements UpdateComponentUseCase {

    private final ComponentPartRepository componentGateway;
    private final MetricsGateway metricsGateway;

    @Override
    @CacheEvict(value = {"components", "componentsByCategory", "componentsByName", "component"}, allEntries = true)
    public ComponentOutput execute(Integer componentId, UpdateComponentCommand request) {
        validateUpdate(componentId);

        ComponentPart component = componentGateway.findById(componentId)
                .orElseThrow(() -> new ComponentNotFoundException("Component not found with id " + componentId));

        if (request.item() != null && !request.item().isEmpty()) {
            component.setName(request.item());
        }

        if (request.description() != null && !request.description().isEmpty()) {
            component.setDescription(request.description());
        }

        if (request.brand() != null && !request.brand().isEmpty()) {
            component.setBrand(request.brand());
        }

        if (request.category() != null && !request.category().isEmpty()) {
            component.setCategory(request.category());
        }

        if (request.price() != null) {
            component.setPrice(request.price());
        }

        if (request.supplier() != null && !request.supplier().isEmpty()) {
            component.setSupplier(request.supplier());
        }

        ComponentPart savedComponent = componentGateway.save(component);
        metricsGateway.increment(MetricName.COMPONENT_UPDATED);
        log.info("Component updated id={}", savedComponent.getId());
        return ComponentOutput.from(savedComponent);
    }

    private void validateUpdate(Integer componentId) {
        if (componentId == null || componentId <= 0) {
            throw new InvalidUpdateComponentException("Component id cannot be null or invalid");
        }
    }
}
