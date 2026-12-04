package com.undercontroll.application.port.in.ticket;

import com.undercontroll.application.dto.ticket.TicketStatus;
import com.undercontroll.application.dto.ticket.TicketSummary;
import java.util.List;

public interface ListTicketsUseCase {
    List<TicketSummary> execute(TicketStatus status, int page, int size);
}
