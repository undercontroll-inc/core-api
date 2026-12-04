package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.NotificationAttempt;

public interface TicketNotificationGateway {
    NotificationAttempt send(Ticket ticket);
}
