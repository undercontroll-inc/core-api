package com.undercontroll.application.dto.order;

import java.util.List;

public record GetOrdersResult(List<OrderOutput> data, long totalElements, int totalPages, int page, int size) {
}
