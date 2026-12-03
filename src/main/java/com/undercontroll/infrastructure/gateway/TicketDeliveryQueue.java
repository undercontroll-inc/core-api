package com.undercontroll.infrastructure.gateway;

import com.undercontroll.domain.model.ticket.DeliveryState;
import com.undercontroll.domain.model.ticket.NotificationAttempt;
import com.undercontroll.infrastructure.mapper.TicketMapper;
import com.undercontroll.infrastructure.persistence.entity.*;
import com.undercontroll.infrastructure.persistence.repository.TicketDeliveryRepository;
import com.undercontroll.infrastructure.persistence.repository.TicketJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Component
@RequiredArgsConstructor
@Transactional
public class TicketDeliveryQueue {
    private final TicketDeliveryRepository deliveryRepository;
    private final TicketJpaRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final Clock clock;

    public Optional<DeliveryClaim> claim() {
        var now = clock.instant();
        return deliveryRepository.findNextForUpdate(now).map(delivery -> {
            delivery.claim(now.plusSeconds(60));
            var ticket = ticketRepository.findById(delivery.getId()).orElseThrow();
            return new DeliveryClaim(ticketMapper.toDomain(ticket), delivery.getLease());
        });
    }

    public Optional<DeliveryState> finish(DeliveryClaim claim, NotificationAttempt attempt) {
        var row = deliveryRepository.findByIdForUpdate(claim.ticket().getId()).orElseThrow();
        if (!claim.lease().equals(row.getLease())) return Optional.empty();
        DeliveryState state = switch (attempt.outcome()) {
            case SENT -> DeliveryState.SENT;
            case FAILED -> DeliveryState.FAILED;
            case RETRY -> row.getAttempts() >= 8 ? DeliveryState.FAILED : DeliveryState.PENDING;
        };
        long delay = Math.max(5L << Math.min(8, row.getAttempts() - 1), attempt.retryAfter().toSeconds());
        row.finish(state, state == DeliveryState.PENDING ? clock.instant().plusSeconds(delay) : null);
        return Optional.of(state);
    }

    public DeliveryBacklog backlog() {
        var stats = deliveryRepository.backlog();
        long oldestSeconds = stats.oldest() == null ? 0 : Duration.between(stats.oldest(), clock.instant()).toSeconds();
        return new DeliveryBacklog(stats.count(), oldestSeconds);
    }
}
