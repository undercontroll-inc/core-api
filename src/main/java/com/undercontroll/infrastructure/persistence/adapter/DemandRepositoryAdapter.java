package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.infrastructure.persistence.mapper.DemandMapper;
import com.undercontroll.infrastructure.persistence.mapper.OrderMapper;
import com.undercontroll.infrastructure.persistence.entity.DemandJpaEntity;
import com.undercontroll.infrastructure.persistence.entity.OrderJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.DemandJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DemandRepositoryAdapter implements DemandRepository {

    private final DemandJpaRepository demandRepository;
    private final DemandMapper demandMapper;
    private final OrderMapper orderMapper;

    @Override
    public Demand save(Demand demand) {
        DemandJpaEntity jpaEntity = demandMapper.toEntityWithId(demand);
        DemandJpaEntity savedEntity = demandRepository.save(jpaEntity);
        return demandMapper.toDomain(savedEntity);
    }

    @Override
    public void deleteById(Integer id) {
        demandRepository.deleteById(id);
    }

    @Override
    public void deleteByOrder(Order order) {
        OrderJpaEntity orderJpaEntity = orderMapper.toEntityWithId(order);
        demandRepository.deleteByOrder(orderJpaEntity);
    }

    @Override
    public Optional<Demand> findById(Integer id) {
        return demandRepository.findById(id).map(demandMapper::toDomain);
    }

    @Override
    public List<Demand> findAll() {
        return demandRepository.findAllWithComponent().stream()
                .map(demandMapper::toDomain)
                .toList();
    }

    @Override
    public List<Demand> findRecent(int limit) {
        return demandRepository.findAllWithComponent(PageRequest.of(0, Math.max(1, limit))).stream()
                .map(demandMapper::toDomain)
                .toList();
    }

    @Override
    public List<Demand> findByOrder(Order order) {
        OrderJpaEntity orderJpaEntity = orderMapper.toEntityWithId(order);
        return demandRepository.findByOrder(orderJpaEntity).stream()
                .map(demandMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Demand> findByOrderAndComponentId(Order order, Integer componentId) {
        OrderJpaEntity orderJpaEntity = orderMapper.toEntityWithId(order);
        return demandRepository.findByOrderAndComponent_Id(orderJpaEntity, componentId)
                .map(demandMapper::toDomain);
    }

}
