package com.undercontroll.infrastructure.persistence.repository;

import java.time.Instant;

public record DeliveryQueueStats(long count, Instant oldest) {}
