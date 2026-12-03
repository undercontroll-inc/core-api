package com.undercontroll.application.dto.dashboard;

import java.util.List;

public record CustomerTypeResponse(
        List<CustomerTypeResponseDataPoint> dataPoints
) {
    
}
