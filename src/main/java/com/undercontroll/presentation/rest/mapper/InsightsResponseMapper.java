package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.application.dto.insights.GetMarketInsightsResult;
import com.undercontroll.application.dto.insights.MarketInsightsProjection;
import com.undercontroll.application.dto.insights.MarketInsightsView;
import com.undercontroll.presentation.rest.response.insights.MarketInsightsResponse;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface InsightsResponseMapper {
    MarketInsightsResponse toResponse(MarketInsightsView view);

    static MarketInsightsResponse from(GetMarketInsightsResult result) {
        return Mappers.getMapper(InsightsResponseMapper.class).toResponse(MarketInsightsProjection.from(result));
    }
}
