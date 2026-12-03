package com.undercontroll.application.dto.dashboard;

public record TopAppliancesResponseApplianceCount(
        String type,
        String brand,
        Long count
) {
}
