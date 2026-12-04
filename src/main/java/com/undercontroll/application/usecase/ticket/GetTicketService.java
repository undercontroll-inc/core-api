package com.undercontroll.application.usecase.ticket;

import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.application.dto.ticket.TicketDetail;
import com.undercontroll.application.port.in.ticket.GetTicketUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetTicketService implements GetTicketUseCase {
    private final TicketRepository ticketGateway;

    @Override
    public TicketDetail execute(UUID id) {
        return TicketResultMapper.detail(ticketGateway.detail(id));
    }
}
