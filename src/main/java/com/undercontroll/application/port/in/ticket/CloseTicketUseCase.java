package com.undercontroll.application.port.in.ticket;

import com.undercontroll.domain.model.ticket.TicketDetail;
import java.util.UUID;

public interface CloseTicketUseCase {
    TicketDetail execute(UUID id, String resolution);
}
