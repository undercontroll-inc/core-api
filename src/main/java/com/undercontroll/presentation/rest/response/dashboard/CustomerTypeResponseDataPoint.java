package com.undercontroll.presentation.rest.response.dashboard;

import java.time.LocalDate;

public record CustomerTypeResponseDataPoint(
        LocalDate date,
        Long recurrentCustomers,
        Long newCustomers
) {
}
