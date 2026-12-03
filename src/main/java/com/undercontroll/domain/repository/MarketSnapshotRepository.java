package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.market.PublishedMarketSnapshot;
import java.util.Optional;

public interface MarketSnapshotRepository {

    Optional<PublishedMarketSnapshot> findPublished();
}
