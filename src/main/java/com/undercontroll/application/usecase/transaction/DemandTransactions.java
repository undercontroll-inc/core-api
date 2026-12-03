package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.repository.DemandRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class DemandTransactions implements DemandRepository {

    private final DemandRepository operations;

    public DemandTransactions(DemandRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public Demand save(Demand demand) {
        return operations.save(demand);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        operations.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByOrder(Order order) {
        operations.deleteByOrder(order);
    }

    @Override
    public Optional<Demand> findById(Integer id) {
        return operations.findById(id);
    }

    @Override
    public List<Demand> findAll() {
        return operations.findAll();
    }

    @Override
    public List<Demand> findRecent(int limit) {
        return operations.findRecent(limit);
    }

    @Override
    public List<Demand> findByOrder(Order order) {
        return operations.findByOrder(order);
    }

    @Override
    public Optional<Demand> findByOrderAndComponentId(Order order, Integer componentId) {
        return operations.findByOrderAndComponentId(order, componentId);
    }
}
