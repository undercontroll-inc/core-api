package com.undercontroll.domain.usecase.ticket.impl;

import com.undercontroll.domain.gateway.TicketGateway;
import com.undercontroll.domain.usecase.ticket.RetryTicketNotificationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RetryTicketNotificationUseCaseImpl implements RetryTicketNotificationUseCase {
    private final TicketGateway ticketGateway;

    @Override
    public void execute(UUID id) {
        ticketGateway.retry(id);
    }
}
