package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.CreateTicketResult;
import com.undercontroll.domain.model.ticket.TicketDetail;
import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.model.ticket.TicketSummary;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository {
    Optional<CreateTicketResult> existing(Integer userId, UUID reportId);
    CreateTicketResult open(Ticket ticket);
    List<TicketSummary> list(TicketStatus status, int page, int size);
    TicketDetail detail(UUID id);
    TicketDetail close(UUID id, Integer administrator, String resolution, Instant now);
    void retry(UUID id);
}
