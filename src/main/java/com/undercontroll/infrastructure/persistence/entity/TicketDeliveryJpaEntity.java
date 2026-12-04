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
@lombok.Setter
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

}
