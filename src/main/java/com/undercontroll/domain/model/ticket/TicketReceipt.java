package com.undercontroll.domain.model.ticket;

import java.time.Instant;
import java.util.UUID;

public record TicketReceipt(UUID id, TicketStatus status, Instant openedAt) {}
