package com.undercontroll.domain.usecase.ticket.impl;

import com.undercontroll.domain.gateway.CurrentUserIdPort;
import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.domain.model.ticket.TicketDetail;
import com.undercontroll.domain.usecase.ticket.CloseTicketUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloseTicketUseCaseImpl implements CloseTicketUseCase {

    private final TicketRepository ticketGateway;
    private final CurrentUserIdPort currentUserIdPort;
    private final Clock clock;

    @Override
    public TicketDetail execute(UUID id, String resolution) {
        return ticketGateway.close(id, currentUserIdPort.require(), resolution, clock.instant());
    }
}
