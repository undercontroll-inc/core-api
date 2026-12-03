package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.model.order.OrderPhotoKind;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.model.order.OrderPhoto;
import com.undercontroll.infrastructure.persistence.entity.OrderPhotoJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.OrderPhotoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderPhotoRepositoryAdapter implements OrderPhotoRepository {

    private final OrderPhotoJpaRepository photos;

    @Override
    public OrderPhoto save(OrderPhoto photo) {
        return toDomain(photos.save(OrderPhotoJpaEntity.builder()
                .orderId(photo.orderId())
                .kind(photo.kind())
                .storageKey(photo.storageKey())
                .contentType(photo.contentType())
                .size(photo.size())
                .createdAt(photo.createdAt())
                .build()));
    }

    @Override
    public List<OrderPhoto> findByOrderId(Integer orderId) {
        return photos.findByOrderIdOrderByCreatedAtAscIdAsc(orderId).stream().map(OrderPhotoRepositoryAdapter::toDomain).toList();
    }

    @Override
    public Optional<OrderPhoto> findFirstByOrderIdAndKind(Integer orderId, OrderPhotoKind kind) {
        return photos.findFirstByOrderIdAndKindOrderByCreatedAtAscIdAsc(orderId, kind).map(OrderPhotoRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<OrderPhoto> findById(Integer orderId, Long photoId) {
        return photos.findByIdAndOrderId(photoId, orderId).map(OrderPhotoRepositoryAdapter::toDomain);
    }

    @Override
    public long countByOrderId(Integer orderId) {
        return photos.countByOrderId(orderId);
    }

    @Override
    public Optional<OrderPhoto> findByStorageKey(String storageKey) {
        return photos.findByStorageKey(storageKey).map(OrderPhotoRepositoryAdapter::toDomain);
    }

    @Override
    public void delete(Long photoId) {
        photos.deleteById(photoId);
    }

    private static OrderPhoto toDomain(OrderPhotoJpaEntity entity) {
        return new OrderPhoto(entity.getId(), entity.getOrderId(), entity.getKind(), entity.getStorageKey(),
                entity.getContentType(), entity.getSize(), entity.getCreatedAt());
    }
}
