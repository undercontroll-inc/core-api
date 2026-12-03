package com.undercontroll.application.controller.impl;

import com.undercontroll.application.controller.MarketInsightsApi;
import com.undercontroll.application.dto.insights.InsightsResponseMapper;
import com.undercontroll.application.dto.insights.MarketInsightsResponse;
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
