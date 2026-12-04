package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.CreateTicketResult;
import com.undercontroll.domain.model.ticket.TicketDetail;
import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.model.ticket.TicketSummary;
import com.undercontroll.domain.repository.TicketRepository;
import java.time.Instant;
import java.util.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class TicketTransactions implements TicketRepository {

    private final TicketRepository operations;

    public TicketTransactions(TicketRepository operations) {
        this.operations = operations;
    }

    @Override
    public Optional<CreateTicketResult> existing(Integer userId, UUID reportId) {
        return operations.existing(userId, reportId);
    }

    @Override
    public CreateTicketResult open(Ticket ticket) {
        return operations.open(ticket);
    }

    @Override
    public List<TicketSummary> list(TicketStatus status, int page, int size) {
        return operations.list(status, page, size);
    }

    @Override
    public TicketDetail detail(UUID id) {
        return operations.detail(id);
    }

    @Override
    public TicketDetail close(UUID id, Integer administrator, String resolution, Instant now) {
        return operations.close(id, administrator, resolution, now);
    }

    @Override
    public void retry(UUID id) {
        operations.retry(id);
    }
}
