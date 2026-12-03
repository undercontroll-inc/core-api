package com.undercontroll.presentation.rest.response.order;

import java.time.LocalDate;

public record PublicOrderDtoTimelineEntry(String label, LocalDate date) {
}
