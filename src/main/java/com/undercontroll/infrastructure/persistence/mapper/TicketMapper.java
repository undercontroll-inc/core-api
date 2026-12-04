package com.undercontroll.infrastructure.persistence.mapper;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.infrastructure.persistence.entity.TicketJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TicketMapper {

    Ticket toDomain(TicketJpaEntity entity);

    TicketJpaEntity toEntity(Ticket ticket);

}
