package com.undercontroll.infrastructure.gateway;

public record DeliveryBacklog(long count, long oldestSeconds) {}
