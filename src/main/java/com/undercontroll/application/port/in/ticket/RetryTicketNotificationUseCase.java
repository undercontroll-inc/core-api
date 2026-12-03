package com.undercontroll.application.port.in.ticket;

import java.util.UUID;

public interface RetryTicketNotificationUseCase {
    void execute(UUID id);
}
