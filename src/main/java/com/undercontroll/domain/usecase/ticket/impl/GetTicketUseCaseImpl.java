package com.undercontroll.domain.usecase.ticket.impl;

import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.domain.model.ticket.TicketDetail;
import com.undercontroll.domain.usecase.ticket.GetTicketUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetTicketUseCaseImpl implements GetTicketUseCase {
    private final TicketRepository ticketGateway;

    @Override
    public TicketDetail execute(UUID id) {
        return ticketGateway.detail(id);
    }
}
