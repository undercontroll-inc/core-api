package com.undercontroll.application.controller.impl;

import com.undercontroll.application.controller.MarketAnalyticsApi;
import com.undercontroll.application.dto.analytics.MarketAnalyticsResponse;
import com.undercontroll.application.mapper.MarketAnalyticsDtoMapper;
import com.undercontroll.application.port.in.analytics.GetMarketAnalyticsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MarketAnalyticsController implements MarketAnalyticsApi {

    private final GetMarketAnalyticsUseCase getMarketAnalyticsPort;
    private final MarketAnalyticsDtoMapper mapper;

    @Override
    public ResponseEntity<MarketAnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(mapper.toResponse(getMarketAnalyticsPort.execute()));
    }
}
