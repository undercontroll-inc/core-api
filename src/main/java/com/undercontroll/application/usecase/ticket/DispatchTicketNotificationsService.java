package com.undercontroll.application.usecase.ticket;

import com.undercontroll.application.port.in.ticket.DispatchTicketNotificationsUseCase;
import com.undercontroll.application.port.out.TicketDeliveryGateway;
import com.undercontroll.domain.model.ticket.DeliveryBacklog;
import com.undercontroll.domain.repository.TicketDeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DispatchTicketNotificationsService implements DispatchTicketNotificationsUseCase {
    private final TicketDeliveryRepository queue;
    private final TicketDeliveryGateway delivery;

    @Override
    public DeliveryBacklog execute() {
        for (int i = 0; i < 10 && !Thread.currentThread().isInterrupted(); i++) {
            var next = queue.claim();
            if (next.isEmpty()) break;
            var claim = next.get();
            delivery.send(claim.ticket(), result -> queue.finish(claim, result));
        }
        return queue.backlog();
    }
}
