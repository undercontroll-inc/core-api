package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.order.OrderPhoto;
import com.undercontroll.domain.model.order.OrderPhotoKind;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class OrderPhotoTransactions implements OrderPhotoRepository {

    private final OrderPhotoRepository operations;

    public OrderPhotoTransactions(OrderPhotoRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public OrderPhoto save(OrderPhoto photo) {
        return operations.save(photo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderPhoto> findByOrderId(Integer orderId) {
        return operations.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderPhoto> findFirstByOrderIdAndKind(Integer orderId, OrderPhotoKind kind) {
        return operations.findFirstByOrderIdAndKind(orderId, kind);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderPhoto> findById(Integer orderId, Long photoId) {
        return operations.findById(orderId, photoId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByOrderId(Integer orderId) {
        return operations.countByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderPhoto> findByStorageKey(String storageKey) {
        return operations.findByStorageKey(storageKey);
    }

    @Override
    @Transactional
    public void delete(Long photoId) {
        operations.delete(photoId);
    }
}
