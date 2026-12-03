package com.undercontroll.domain.repository;

import java.time.Instant;
import java.util.Optional;

public interface ComponentAliasRepository {

    Optional<Integer> find(String supplierKey, String productKey);

    void upsert(String supplierKey, String productKey, Integer componentId, Instant now);
}
