package com.undercontroll.application.usecase.ticket;

import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.application.port.in.ticket.RetryTicketNotificationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RetryTicketNotificationService implements RetryTicketNotificationUseCase {
    private final TicketRepository ticketGateway;

    @Override
    public void execute(UUID id) {
        ticketGateway.retry(id);
    }
}
