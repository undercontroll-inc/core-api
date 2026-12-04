package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import java.util.Optional;
import java.util.function.Function;

public interface TicketDeliveryGateway {
    void send(Ticket ticket, Function<NotificationAttempt, Optional<DeliveryState>> finish);
}
