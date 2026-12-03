package com.undercontroll.application.port.in.ticket;

import com.undercontroll.domain.model.ticket.CreateTicketCommand;
import com.undercontroll.domain.model.ticket.CreateTicketResult;

public interface CreateTicketUseCase {
    CreateTicketResult execute(CreateTicketCommand command);
}
