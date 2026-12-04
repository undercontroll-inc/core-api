package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import java.util.List;
import java.util.Optional;

public interface DemandRepository {

    Demand save(Demand demand);

    void deleteById(Integer id);

    void deleteByOrder(Order order);

    Optional<Demand> findById(Integer id);

    List<Demand> findAll();

    List<Demand> findRecent(int limit);

    List<Demand> findByOrder(Order order);

    Optional<Demand> findByOrderAndComponentId(Order order, Integer componentId);

}
