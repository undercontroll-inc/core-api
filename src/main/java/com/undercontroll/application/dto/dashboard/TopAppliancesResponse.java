package com.undercontroll.application.dto.dashboard;

import java.util.List;

public record TopAppliancesResponse(
        List<TopAppliancesResponseApplianceCount> appliances
) {
    
}
