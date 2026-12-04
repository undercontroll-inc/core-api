package com.undercontroll.application.port.in.ticket;

import com.undercontroll.application.dto.ticket.CreateTicketCommand;
import com.undercontroll.application.dto.ticket.CreateTicketResult;

public interface CreateTicketUseCase {
    CreateTicketResult execute(CreateTicketCommand command);
}
