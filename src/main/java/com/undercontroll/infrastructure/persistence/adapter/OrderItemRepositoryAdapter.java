package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.repository.OrderItemRepository;
import com.undercontroll.infrastructure.persistence.mapper.OrderItemMapper;
import com.undercontroll.infrastructure.persistence.entity.OrderItemJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.OrderItemJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderItemRepositoryAdapter implements OrderItemRepository {

    private final OrderItemJpaRepository orderItemJpaRepository;
    private final OrderItemMapper orderItemMapper;

    @Override
    @Transactional
    public OrderItem save(OrderItem orderItem) {
        OrderItemJpaEntity jpaEntity = orderItemMapper.toEntityWithId(orderItem);
        OrderItemJpaEntity savedEntity = orderItemJpaRepository.save(jpaEntity);
        return orderItemMapper.toDomain(savedEntity);
    }

    @Override
    public void deleteById(Integer id) {
        orderItemJpaRepository.deleteById(id);
    }

    @Override
    public Optional<OrderItem> findById(Integer id) {
        return orderItemJpaRepository.findById(id).map(orderItemMapper::toDomain);
    }

    @Override
    public List<OrderItem> findAll() {
        return orderItemJpaRepository.findAll().stream()
                .map(orderItemMapper::toDomain)
                .toList();
    }

}
