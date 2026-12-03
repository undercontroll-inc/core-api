package com.undercontroll.application.usecase.ticket;

import com.undercontroll.application.port.out.CurrentUserIdPort;
import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.domain.model.ticket.TicketDetail;
import com.undercontroll.application.port.in.ticket.CloseTicketUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloseTicketService implements CloseTicketUseCase {

    private final TicketRepository ticketGateway;
    private final CurrentUserIdPort currentUserIdPort;
    private final Clock clock;

    @Override
    public TicketDetail execute(UUID id, String resolution) {
        return ticketGateway.close(id, currentUserIdPort.require(), resolution, clock.instant());
    }
}
