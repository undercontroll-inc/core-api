package com.undercontroll.presentation.rest.response.order;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "TimelineEntry")
public record PublicOrderDtoTimelineEntry(String label, LocalDate date) {
}
