package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.repository.ComponentPartRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class ComponentPartTransactions implements ComponentPartRepository {

    private final ComponentPartRepository operations;

    public ComponentPartTransactions(ComponentPartRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public ComponentPart save(ComponentPart component) {
        return operations.save(component);
    }

    @Override
    public boolean existsById(Integer id) {
        return operations.existsById(id);
    }

    @Override
    @Transactional
    public Optional<ComponentPart> addStock(Integer id, long quantity, Double price) {
        return operations.addStock(id, quantity, price);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        operations.deleteById(id);
    }

    @Override
    public Optional<ComponentPart> findById(Integer id) {
        return operations.findById(id);
    }

    @Override
    public List<ComponentPart> findAll(int limit) {
        return operations.findAll(limit);
    }

    @Override
    public List<ComponentPart> findLowStock(long maxQuantity, int limit) {
        return operations.findLowStock(maxQuantity, limit);
    }

    @Override
    public List<ComponentPart> findLowestStock(int limit) {
        return operations.findLowestStock(limit);
    }

    @Override
    public List<ComponentPart> findByName(String name, int limit) {
        return operations.findByName(name, limit);
    }

    @Override
    public List<ComponentPart> searchByName(String name, int limit) {
        return operations.searchByName(name, limit);
    }

    @Override
    public List<ComponentPart> findByCategory(String category, int limit) {
        return operations.findByCategory(category, limit);
    }

    @Override
    public List<ComponentPart> searchByCategory(String category, int limit) {
        return operations.searchByCategory(category, limit);
    }
}
