package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.ticket.DeliveryState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "TicketDelivery")
@Table(name = "ticket_delivery", indexes = @Index(columnList = "state,due_at"))
@Getter
@NoArgsConstructor
public class TicketDeliveryJpaEntity {


    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    private DeliveryState state;

    private Instant dueAt;
    private Instant createdAt;
    private int attempts;
    private UUID lease;

    public TicketDeliveryJpaEntity(UUID id, Instant now) {
        this.id = id;
        createdAt = now;
        reset(now);
    }

    public void reset(Instant now) {
        finish(DeliveryState.PENDING, now);
        attempts = 0;
    }

    public void claim(Instant expiry) {
        state = DeliveryState.SENDING;
        lease = UUID.randomUUID();
        dueAt = expiry;
        attempts++;
    }

    public void finish(DeliveryState outcome, Instant next) {
        state = outcome;
        dueAt = next;
        lease = null;
    }
}
