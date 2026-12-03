package com.undercontroll.infrastructure.persistence.adapter;

import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import com.undercontroll.infrastructure.persistence.mapper.TicketMapper;
import com.undercontroll.infrastructure.persistence.repository.TicketDeliveryJpaRepository;
import com.undercontroll.infrastructure.persistence.repository.TicketJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.undercontroll.infrastructure.persistence.mapper.TicketDeliveryMapper;
import java.time.*;
import com.undercontroll.domain.repository.TicketDeliveryRepository;
import java.util.*;
import com.undercontroll.domain.model.ticket.DeliveryBacklog;
import com.undercontroll.domain.model.ticket.DeliveryClaim;

@Component
@RequiredArgsConstructor
public class TicketDeliveryRepositoryAdapter implements TicketDeliveryRepository {
    private final TicketDeliveryJpaRepository deliveryRepository;
    private final TicketJpaRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final Clock clock;

    @Override
    public Optional<DeliveryClaim> claim() {
        var now = clock.instant();
        return deliveryRepository.findNextForUpdate(now).map(delivery -> {
            TicketDeliveryMapper.update(delivery, TicketDeliveryMapper.toDomain(delivery).claim(now));
            var ticket = ticketRepository.findById(delivery.getId()).orElseThrow();
            return new DeliveryClaim(ticketMapper.toDomain(ticket), delivery.getLease());
        });
    }

    @Override
    public Optional<DeliveryState> finish(DeliveryClaim claim, NotificationAttempt attempt) {
        var row = deliveryRepository.findByIdForUpdate(claim.ticket().getId()).orElseThrow();
        return TicketDeliveryMapper.toDomain(row).finish(claim.lease(), attempt, clock.instant()).map(delivery -> {
            TicketDeliveryMapper.update(row, delivery);
            return delivery.state();
        });
    }

    @Override
    public DeliveryBacklog backlog() {
        var stats = deliveryRepository.backlog();
        long oldestSeconds = stats.oldest() == null ? 0 : Duration.between(stats.oldest(), clock.instant()).toSeconds();
        return new DeliveryBacklog(stats.count(), oldestSeconds);
    }
}
