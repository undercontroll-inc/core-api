package com.undercontroll.infrastructure.ai;

public record DemandLine(Integer id, Integer orderId, Integer componentId, String componentName, Long quantity) {
}
