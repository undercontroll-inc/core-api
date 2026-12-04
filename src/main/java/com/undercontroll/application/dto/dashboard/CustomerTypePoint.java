package com.undercontroll.application.dto.dashboard;

import java.time.LocalDate;

public record CustomerTypePoint(LocalDate date, Long recurrentCustomers, Long newCustomers) {
}
