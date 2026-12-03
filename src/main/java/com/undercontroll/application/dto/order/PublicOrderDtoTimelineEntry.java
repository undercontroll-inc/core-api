package com.undercontroll.application.dto.order;

import java.time.LocalDate;

public record PublicOrderDtoTimelineEntry(String label, LocalDate date) {
}
