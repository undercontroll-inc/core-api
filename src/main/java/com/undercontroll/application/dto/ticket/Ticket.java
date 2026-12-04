package com.undercontroll.application.dto.ticket;

import java.time.Instant;
import java.util.UUID;

public record Ticket(
        UUID id,
        UUID clientReportId,
        TicketOrigin origin,
        TicketStatus status,
        Integer closedBy,
        String resolution,
        Integer userId,
        String userPhone,
        String userEmail,
        String content,
        String screenOpened,
        String os,
        String deviceModel,
        String appVersion,
        String stackTrace,
        Instant openedAt,
        Instant closedAt) {
}
