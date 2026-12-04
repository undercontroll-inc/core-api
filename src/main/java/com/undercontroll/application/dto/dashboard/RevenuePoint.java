package com.undercontroll.application.dto.dashboard;

import java.time.LocalDate;

public record RevenuePoint(LocalDate date, Double revenue, Double profit, Long orderCount) {
}
