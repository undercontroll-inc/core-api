package com.undercontroll.domain.model.storage;

import java.time.Duration;
import java.util.Set;

public record StoragePolicy(
        StorageBucket bucket,
        String prefix,
        Set<StorageFileType> allowedTypes,
        long maxBytes,
        Duration uploadTtl,
        Duration readTtl,
        boolean attachment
) {

    public boolean allows(StorageFileType type) {
        return allowedTypes.contains(type);
    }
}
