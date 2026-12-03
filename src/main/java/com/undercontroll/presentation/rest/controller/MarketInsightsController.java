package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.mapper.InsightsResponseMapper;
import com.undercontroll.presentation.rest.response.insights.MarketInsightsResponse;
import com.undercontroll.application.port.in.insights.GetMarketInsightsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MarketInsightsController implements MarketInsightsApi {

    private final GetMarketInsightsUseCase getMarketInsightsPort;

    @Override
    public ResponseEntity<MarketInsightsResponse> getInsights() {
        return ResponseEntity.ok(InsightsResponseMapper.from(getMarketInsightsPort.execute()));
    }
}
