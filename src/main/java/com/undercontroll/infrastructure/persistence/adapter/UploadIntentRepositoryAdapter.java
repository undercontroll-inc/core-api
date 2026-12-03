package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.repository.UploadIntentRepository;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.model.storage.UploadIntent;
import com.undercontroll.domain.model.storage.UploadIntentStatus;
import com.undercontroll.infrastructure.persistence.entity.StorageUploadJpaEntity;
import com.undercontroll.infrastructure.persistence.repository.StorageUploadJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class UploadIntentRepositoryAdapter implements UploadIntentRepository {

    private final StorageUploadJpaRepository uploads;

    @Override
    @Transactional
    public UploadIntent save(UploadIntent intent) {
        return toDomain(uploads.save(StorageUploadJpaEntity.builder()
                .id(intent.id())
                .area(intent.area())
                .objectKey(intent.objectKey())
                .ownerUserId(intent.ownerUserId())
                .reference(intent.reference())
                .kind(intent.kind())
                .originalName(intent.originalName())
                .contentType(intent.contentType())
                .sizeBytes(intent.sizeBytes())
                .status(intent.status())
                .expiresAt(intent.expiresAt())
                .createdAt(intent.createdAt())
                .completedAt(intent.completedAt())
                .build()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UploadIntent> findById(UUID id) {
        return uploads.findById(id).map(UploadIntentRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional
    public boolean markCompleted(UUID id, Instant now) {
        return uploads.transition(id, UploadIntentStatus.COMPLETED, now, UploadIntentStatus.PENDING) == 1;
    }

    @Override
    @Transactional
    public void markRejected(UUID id, Instant now) {
        uploads.transition(id, UploadIntentStatus.REJECTED, now, UploadIntentStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending(StorageArea area, String reference, Instant now) {
        return uploads.countPending(area, reference, now, UploadIntentStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UploadIntent> findExpiredPending(Instant before, int limit) {
        return uploads.findExpired(UploadIntentStatus.PENDING, before, PageRequest.of(0, limit)).stream()
                .map(UploadIntentRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        uploads.deleteById(id);
    }

    private static UploadIntent toDomain(StorageUploadJpaEntity entity) {
        return new UploadIntent(entity.getId(), entity.getArea(), entity.getObjectKey(), entity.getOwnerUserId(),
                entity.getReference(), entity.getKind(), entity.getOriginalName(), entity.getContentType(),
                entity.getSizeBytes(), entity.getStatus(), entity.getExpiresAt(), entity.getCreatedAt(),
                entity.getCompletedAt());
    }
}
