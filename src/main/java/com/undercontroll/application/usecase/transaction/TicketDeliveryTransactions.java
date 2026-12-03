package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.ticket.DeliveryBacklog;
import com.undercontroll.domain.model.ticket.DeliveryClaim;
import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import com.undercontroll.domain.repository.TicketDeliveryRepository;
import java.time.*;
import java.util.*;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class TicketDeliveryTransactions implements TicketDeliveryRepository {

    private final TicketDeliveryRepository operations;

    public TicketDeliveryTransactions(TicketDeliveryRepository operations) {
        this.operations = operations;
    }

    @Override
    public Optional<DeliveryClaim> claim() {
        return operations.claim();
    }

    @Override
    public Optional<DeliveryState> finish(DeliveryClaim claim, NotificationAttempt attempt) {
        return operations.finish(claim, attempt);
    }

    @Override
    public DeliveryBacklog backlog() {
        return operations.backlog();
    }
}
