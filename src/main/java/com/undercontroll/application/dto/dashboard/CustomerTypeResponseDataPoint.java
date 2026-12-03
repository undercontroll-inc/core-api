package com.undercontroll.application.dto.dashboard;

import java.time.LocalDate;

public record CustomerTypeResponseDataPoint(
        LocalDate date,
        Long recurrentCustomers,
        Long newCustomers
) {
}
