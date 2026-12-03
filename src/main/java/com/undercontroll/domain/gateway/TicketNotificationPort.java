package com.undercontroll.domain.gateway;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.NotificationAttempt;

public interface TicketNotificationPort {
    NotificationAttempt send(Ticket ticket);
}
