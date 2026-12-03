package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.insight.MarketInsightPublication;
import java.util.Optional;

public interface InsightPublicationRepository {

    Optional<MarketInsightPublication> findLatest();
}
