package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.repository.ComponentAliasRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public class ComponentAliasTransactions implements ComponentAliasRepository {

    private final ComponentAliasRepository operations;

    public ComponentAliasTransactions(ComponentAliasRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Integer> find(String supplierKey, String productKey) {
        return operations.find(supplierKey, productKey);
    }

    @Override
    @Transactional
    public void upsert(String supplierKey, String productKey, Integer componentId, Instant now) {
        operations.upsert(supplierKey, productKey, componentId, now);
    }
}
