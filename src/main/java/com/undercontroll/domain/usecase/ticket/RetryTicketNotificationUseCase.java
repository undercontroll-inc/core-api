package com.undercontroll.domain.usecase.ticket;

import java.util.UUID;

public interface RetryTicketNotificationUseCase {
    void execute(UUID id);
}
