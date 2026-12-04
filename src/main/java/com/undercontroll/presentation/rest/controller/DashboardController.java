package com.undercontroll.presentation.rest.controller;

import com.undercontroll.application.port.in.order.GetOrdersByStatusUseCase;
import com.undercontroll.presentation.rest.response.dashboard.CustomerTypeResponse;
import com.undercontroll.presentation.rest.response.dashboard.DashboardMetricsResponse;
import com.undercontroll.presentation.rest.response.dashboard.OrdersByStatusResponse;
import com.undercontroll.presentation.rest.response.dashboard.RevenueEvolutionResponse;
import com.undercontroll.presentation.rest.response.dashboard.TopAppliancesResponse;
import com.undercontroll.presentation.rest.response.dashboard.TopComponentsResponse;
import com.undercontroll.presentation.rest.mapper.DashboardDtoMapper;
import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import com.undercontroll.application.port.in.dashboard.GetAverageRepairTimeUseCase;
import com.undercontroll.application.port.in.dashboard.GetProfitMarginUseCase;
import com.undercontroll.application.port.in.dashboard.GetTotalRevenueUseCase;
import com.undercontroll.application.port.in.dashboard.GetOngoingOrdersUseCase;
import com.undercontroll.application.port.in.dashboard.GetTopAppliancesUseCase;
import com.undercontroll.application.port.in.dashboard.GetAverageOrderPriceUseCase;
import com.undercontroll.application.port.in.dashboard.GetCustomerTypeEvolutionUseCase;
import com.undercontroll.application.port.in.dashboard.GetRevenueEvolutionUseCase;
import com.undercontroll.application.port.in.dashboard.GetTopComponentsUseCase;

@RestController
@RequiredArgsConstructor
public class DashboardController implements DashboardApi {

    private final GetTotalRevenueUseCase getTotalRevenuePort;
    private final GetProfitMarginUseCase getProfitMarginPort;
    private final GetAverageOrderPriceUseCase getAverageOrderPricePort;
    private final GetOngoingOrdersUseCase getOngoingOrdersPort;
    private final GetAverageRepairTimeUseCase getAverageRepairTimePort;
    private final GetRevenueEvolutionUseCase getRevenueEvolutionPort;
    private final GetCustomerTypeEvolutionUseCase getCustomerTypeEvolutionPort;
    private final GetOrdersByStatusUseCase getOrdersByStatusPort;
    private final GetTopAppliancesUseCase getTopAppliancesPort;
    private final GetTopComponentsUseCase getTopComponentsPort;
    private final DashboardDtoMapper mapper;

    @Override
    public ResponseEntity<DashboardMetricsResponse> getDashboardMetrics(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new DashboardMetricsResponse(getTotalRevenuePort.execute(period, status)));
    }

    @Override
    public ResponseEntity<DashboardMetricsResponse> getProfitMargin(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new DashboardMetricsResponse(getProfitMarginPort.execute(period, status)));
    }

    @Override
    public ResponseEntity<DashboardMetricsResponse> getAverageOrderPrice(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new DashboardMetricsResponse(getAverageOrderPricePort.execute(period, status)));
    }

    @Override
    public ResponseEntity<DashboardMetricsResponse> getOngoingOrders(PeriodFilter period) {
        return ResponseEntity.ok(new DashboardMetricsResponse(getOngoingOrdersPort.execute(period)));
    }

    @Override
    public ResponseEntity<DashboardMetricsResponse> getAverageRepairTime(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new DashboardMetricsResponse(getAverageRepairTimePort.execute(period, status)));
    }

    @Override
    public ResponseEntity<RevenueEvolutionResponse> getRevenueEvolution(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new RevenueEvolutionResponse(mapper.toRevenuePoints(getRevenueEvolutionPort.execute(period, status))));
    }

    @Override
    public ResponseEntity<CustomerTypeResponse> getCustomerTypeEvolution(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new CustomerTypeResponse(mapper.toCustomerTypePoints(getCustomerTypeEvolutionPort.execute(period, status))));
    }

    @Override
    public ResponseEntity<OrdersByStatusResponse> getOrdersByStatus(PeriodFilter period) {
        return ResponseEntity.ok(new OrdersByStatusResponse(mapper.toStatusCounts(getOrdersByStatusPort.execute(period))));
    }

    @Override
    public ResponseEntity<TopAppliancesResponse> getTopAppliances(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new TopAppliancesResponse(mapper.toApplianceCounts(getTopAppliancesPort.execute(period, status))));
    }

    @Override
    public ResponseEntity<TopComponentsResponse> getTopComponents(PeriodFilter period, StatusFilter status) {
        return ResponseEntity.ok(new TopComponentsResponse(mapper.toComponentUsages(getTopComponentsPort.execute(period, status))));
    }
}
