package com.undercontroll.application.usecase.ticket;

import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.application.dto.ticket.TicketStatus;
import com.undercontroll.application.dto.ticket.TicketSummary;
import com.undercontroll.application.port.in.ticket.ListTicketsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ListTicketsService implements ListTicketsUseCase {
    private final TicketRepository ticketGateway;

    @Override
    public List<TicketSummary> execute(TicketStatus status, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new InvalidTicketException("Invalid page or size (1-100)");
        }
        var filter = status == null ? null : com.undercontroll.domain.model.ticket.TicketStatus.valueOf(status.name());
        return ticketGateway.list(filter, page, size).stream().map(TicketResultMapper::summary).toList();
    }
}
