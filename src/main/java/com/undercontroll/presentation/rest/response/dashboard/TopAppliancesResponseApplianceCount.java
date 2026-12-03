package com.undercontroll.presentation.rest.response.dashboard;



public record TopAppliancesResponseApplianceCount(
        String type,
        String brand,
        Long count
) {
}
