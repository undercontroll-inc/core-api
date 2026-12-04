package com.undercontroll.application.dto.order;

import java.time.LocalDate;

public record PublicOrderViewTimelineEntry(String label, LocalDate date) {
}
