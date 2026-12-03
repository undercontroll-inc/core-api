package com.undercontroll.domain.usecase.ticket;

import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.model.ticket.TicketSummary;
import java.util.List;

public interface ListTicketsUseCase {
    List<TicketSummary> execute(TicketStatus status, int page, int size);
}
