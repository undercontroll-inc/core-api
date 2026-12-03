package com.undercontroll.application.port.in.ticket;

import com.undercontroll.domain.model.ticket.TicketDetail;
import java.util.UUID;

public interface GetTicketUseCase {
    TicketDetail execute(UUID id);
}
