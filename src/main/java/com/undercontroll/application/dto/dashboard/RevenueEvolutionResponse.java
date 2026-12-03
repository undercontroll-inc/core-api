package com.undercontroll.application.dto.dashboard;

import java.util.List;

public record RevenueEvolutionResponse(
        List<RevenueEvolutionResponseDataPoint> dataPoints
) {
    
}
