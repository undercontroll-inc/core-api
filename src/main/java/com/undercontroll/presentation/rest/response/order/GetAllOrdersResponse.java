package com.undercontroll.presentation.rest.response.order;

import java.util.List;

public record GetAllOrdersResponse(
        List<OrderEnrichedDto> data,
        long totalElements,
        int totalPages,
        int page,
        int size
) {}
