package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.ticket.DeliveryBacklog;
import com.undercontroll.domain.model.ticket.DeliveryClaim;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import java.util.Optional;

public interface TicketDeliveryRepository {
    Optional<DeliveryClaim> claim();

    Optional<DeliveryState> finish(DeliveryClaim claim, NotificationAttempt attempt);

    DeliveryBacklog backlog();
}
