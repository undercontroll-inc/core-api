package com.undercontroll.application.usecase.component;

import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.exception.ComponentNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.undercontroll.domain.repository.ComponentPartRepository;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ManageComponentStockService {

    private final ComponentPartRepository components;

    public Optional<ComponentPart> findComponentById(Integer componentId) {
        return components.findById(componentId);
    }

    public void decreaseStock(Integer componentId, Integer quantity) {
        log.info("Attempting to decrease stock for component {} by {} units", componentId, quantity);

        ComponentPart component = findComponentById(componentId)
                .orElseThrow(() -> {
                    log.error("Component not found with ID: {}", componentId);
                    return new ComponentNotFoundException("Component not found with id " + componentId);
                });

        component.decreaseStock(quantity);
        components.save(component);

        log.info("Stock decreased successfully for component {}. New quantity: {}",
                componentId, component.getQuantity());
    }

    public void increaseStock(Integer componentId, Integer quantity) {
        log.info("Attempting to increase stock for component {} by {} units", componentId, quantity);

        ComponentPart component = findComponentById(componentId)
                .orElseThrow(() -> {
                    log.error("Component not found with ID: {}", componentId);
                    return new ComponentNotFoundException("Component not found with id " + componentId);
                });

        component.increaseStock(quantity);
        components.save(component);

        log.info("Stock increased successfully for component {}. New quantity: {}",
                componentId, component.getQuantity());
    }

    public void validateStockAvailability(ComponentPart component, Integer requiredQuantity) {
        component.requireStock(requiredQuantity);
    }
}
