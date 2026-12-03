package com.undercontroll.domain.usecase.ticket.impl;

import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.domain.usecase.ticket.RetryTicketNotificationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RetryTicketNotificationUseCaseImpl implements RetryTicketNotificationUseCase {
    private final TicketRepository ticketGateway;

    @Override
    public void execute(UUID id) {
        ticketGateway.retry(id);
    }
}
