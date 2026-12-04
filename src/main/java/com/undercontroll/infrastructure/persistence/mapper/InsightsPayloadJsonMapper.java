package com.undercontroll.infrastructure.persistence.mapper;

import com.undercontroll.domain.model.insight.InsightsPayload;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InsightsPayloadJsonMapper {

    InsightsPayload toDomain(InsightsPayloadJson json);

    InsightsPayloadJson toJson(InsightsPayload payload);
}
