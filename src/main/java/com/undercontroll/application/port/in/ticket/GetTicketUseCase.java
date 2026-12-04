package com.undercontroll.application.port.in.ticket;

import com.undercontroll.application.dto.ticket.TicketDetail;
import java.util.UUID;

public interface GetTicketUseCase {
    TicketDetail execute(UUID id);
}
