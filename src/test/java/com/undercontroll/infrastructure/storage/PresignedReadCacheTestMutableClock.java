package com.undercontroll.infrastructure.storage;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

final class PresignedReadCacheTestMutableClock extends Clock {
    Instant now = Instant.parse("2026-11-08T12:00:00Z");

    @Override
    public ZoneId getZone() {
        return ZoneId.of("UTC");
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now;
    }
}
