package com.undercontroll.domain.model.ticket;

import com.undercontroll.domain.exception.DeliveryStateConflictException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public record TicketDelivery(UUID id, DeliveryState state, Instant dueAt, Instant createdAt, int attempts, UUID lease) {

    public static TicketDelivery pending(UUID id, Instant now) {
        return new TicketDelivery(id, DeliveryState.PENDING, now, now, 0, null);
    }

    public TicketDelivery claim(Instant now) {
        return new TicketDelivery(id, DeliveryState.SENDING, now.plusSeconds(60), createdAt, attempts + 1, UUID.randomUUID());
    }

    public Optional<TicketDelivery> finish(UUID claimedLease, NotificationAttempt attempt, Instant now) {
        if (!claimedLease.equals(lease)) {
            return Optional.empty();
        }
        DeliveryState next = switch (attempt.outcome()) {
            case SENT -> DeliveryState.SENT;
            case FAILED -> DeliveryState.FAILED;
            case RETRY -> attempts >= 8 ? DeliveryState.FAILED : DeliveryState.PENDING;
        };
        long delay = Math.max(5L << Math.min(8, attempts - 1), attempt.retryAfter().toSeconds());
        Instant due = next == DeliveryState.PENDING ? now.plusSeconds(delay) : null;
        return Optional.of(new TicketDelivery(id, next, due, createdAt, attempts, null));
    }

    public TicketDelivery retry(Instant now) {
        if (state != DeliveryState.FAILED) {
            throw new DeliveryStateConflictException("Only failed notifications can be requeued");
        }
        return new TicketDelivery(id, DeliveryState.PENDING, now, createdAt, 0, null);
    }
}
