package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.analytics.GetMarketAnalyticsResult;
import com.undercontroll.application.dto.analytics.MarketAnalyticsResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MarketAnalyticsDtoMapper {

    MarketAnalyticsResponse toResponse(GetMarketAnalyticsResult output);
}
