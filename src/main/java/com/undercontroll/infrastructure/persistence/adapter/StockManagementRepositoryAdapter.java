package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.exception.ComponentNotFoundException;
import com.undercontroll.application.port.out.StockManagementGateway;
import com.undercontroll.infrastructure.persistence.mapper.ComponentPartMapper;
import com.undercontroll.infrastructure.persistence.entity.ComponentPartJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.ComponentJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class StockManagementRepositoryAdapter implements StockManagementGateway {

    private final ComponentJpaRepository componentJpaRepository;
    private final ComponentPartMapper componentPartMapper;

    @Override
    public Optional<ComponentPart> findComponentById(Integer componentId) {
        return componentJpaRepository.findById(componentId)
                .map(componentPartMapper::toDomain);
    }

    @Override
    public ComponentPart save(ComponentPart component) {
        ComponentPartJpaEntity jpaEntity = componentPartMapper.toEntityWithId(component);
        ComponentPartJpaEntity savedEntity = componentJpaRepository.save(jpaEntity);
        return componentPartMapper.toDomain(savedEntity);
    }

    @Override
    @CacheEvict(value = {"components", "componentsByCategory", "componentsByName", "component"}, allEntries = true)
    public void decreaseStock(Integer componentId, Integer quantity) {
        log.info("Attempting to decrease stock for component {} by {} units", componentId, quantity);

        ComponentPart component = findComponentById(componentId)
                .orElseThrow(() -> {
                    log.error("Component not found with ID: {}", componentId);
                    return new ComponentNotFoundException("Component not found with id " + componentId);
                });

        component.decreaseStock(quantity);
        save(component);

        log.info("Stock decreased successfully for component {}. New quantity: {}",
                componentId, component.getQuantity());
    }

    @Override
    @CacheEvict(value = {"components", "componentsByCategory", "componentsByName", "component"}, allEntries = true)
    public void increaseStock(Integer componentId, Integer quantity) {
        log.info("Attempting to increase stock for component {} by {} units", componentId, quantity);

        ComponentPart component = findComponentById(componentId)
                .orElseThrow(() -> {
                    log.error("Component not found with ID: {}", componentId);
                    return new ComponentNotFoundException("Component not found with id " + componentId);
                });

        component.increaseStock(quantity);
        save(component);

        log.info("Stock increased successfully for component {}. New quantity: {}",
                componentId, component.getQuantity());
    }

    @Override
    public void validateStockAvailability(ComponentPart component, Integer requiredQuantity) {
        component.requireStock(requiredQuantity);
    }
}
