package com.undercontroll.presentation.rest.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "DataPoint")
public record CustomerTypeResponseDataPoint(
        LocalDate date,
        Long recurrentCustomers,
        Long newCustomers
) {
}
