package com.undercontroll.application.dto.ticket;

import java.time.Instant;
import java.util.UUID;

public record TicketSummary(UUID id, TicketOrigin origin, TicketStatus status, Instant openedAt) {}
