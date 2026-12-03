package com.undercontroll.domain.model.event;

import java.time.Duration;
import java.util.UUID;

public record TicketClosedEvent(UUID ticketId, Duration resolutionTime) {}
