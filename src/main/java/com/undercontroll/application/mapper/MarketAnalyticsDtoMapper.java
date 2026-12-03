package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.analytics.MarketAnalyticsResponse;
import com.undercontroll.application.port.in.analytics.GetMarketAnalyticsUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MarketAnalyticsDtoMapper {

    MarketAnalyticsResponse toResponse(GetMarketAnalyticsUseCase.Output output);
}
