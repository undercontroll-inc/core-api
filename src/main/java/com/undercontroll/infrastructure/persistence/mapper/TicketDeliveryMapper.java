package com.undercontroll.infrastructure.persistence.mapper;

import com.undercontroll.domain.model.ticket.TicketDelivery;
import com.undercontroll.infrastructure.persistence.entity.TicketDeliveryJpaEntity;

public final class TicketDeliveryMapper {

    private TicketDeliveryMapper() {
    }

    public static TicketDelivery toDomain(TicketDeliveryJpaEntity row) {
        return new TicketDelivery(row.getId(), row.getState(), row.getDueAt(), row.getCreatedAt(), row.getAttempts(), row.getLease());
    }

    public static TicketDeliveryJpaEntity toEntity(TicketDelivery delivery) {
        TicketDeliveryJpaEntity row = new TicketDeliveryJpaEntity();
        row.setId(delivery.id());
        row.setCreatedAt(delivery.createdAt());
        update(row, delivery);
        return row;
    }

    public static void update(TicketDeliveryJpaEntity row, TicketDelivery delivery) {
        row.setState(delivery.state());
        row.setDueAt(delivery.dueAt());
        row.setAttempts(delivery.attempts());
        row.setLease(delivery.lease());
    }
}
