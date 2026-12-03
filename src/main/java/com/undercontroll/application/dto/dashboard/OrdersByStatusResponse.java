package com.undercontroll.application.dto.dashboard;

import java.util.List;

public record OrdersByStatusResponse(
        List<OrdersByStatusResponseStatusCount> statusCounts
) {
    
}
