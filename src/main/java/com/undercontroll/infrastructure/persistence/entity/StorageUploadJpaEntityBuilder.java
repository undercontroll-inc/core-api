package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.model.storage.UploadIntentStatus;
import java.time.Instant;
import java.util.UUID;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class StorageUploadJpaEntityBuilder {
    private UUID id;
    private StorageArea area;
    private String objectKey;
    private Integer ownerUserId;
    private String reference;
    private String kind;
    private String originalName;
    private String contentType;
    private long sizeBytes;
    private UploadIntentStatus status;
    private Instant expiresAt;
    private Instant createdAt;
    private Instant completedAt;

    StorageUploadJpaEntityBuilder() {}

    public StorageUploadJpaEntity build() {
        return new StorageUploadJpaEntity(
                id,
                area,
                objectKey,
                ownerUserId,
                reference,
                kind,
                originalName,
                contentType,
                sizeBytes,
                status,
                expiresAt,
                createdAt,
                completedAt);
    }
}
