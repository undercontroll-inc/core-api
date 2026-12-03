package com.undercontroll.presentation.rest.response.dashboard;

import java.util.List;

public record OrdersByStatusResponse(
        List<OrdersByStatusResponseStatusCount> statusCounts
) {
    
}
