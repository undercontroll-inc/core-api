package com.undercontroll.domain.event;

import java.time.Duration;
import java.util.UUID;

public record TicketClosedEvent(UUID ticketId, Duration resolutionTime) {}
