package com.undercontroll.application.port.in.ticket;

import com.undercontroll.domain.model.ticket.DeliveryBacklog;

public interface DispatchTicketNotificationsUseCase {
    DeliveryBacklog execute();
}
