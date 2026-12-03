package com.undercontroll.domain.usecase.ticket;

import com.undercontroll.domain.model.ticket.CreateTicketCommand;
import com.undercontroll.domain.model.ticket.CreateTicketResult;

public interface CreateTicketUseCase {
    CreateTicketResult execute(CreateTicketCommand command);
}
