package com.undercontroll.infrastructure.storage;

import java.time.Instant;

record PresignedReadCacheSigned(String url, Instant expiresAt) {
}
