package com.undercontroll.application.usecase.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.dashboard.GetProfitMarginUseCase;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GetProfitMarginService implements GetProfitMarginUseCase {

    private final OrderRepository orderGateway;

    @Override
    @Cacheable(value = "dashboardMetrics", key = "#period.toString() + '-' + #status.toString() + '-profitMargin'", unless = "#result == null")
    public Double execute(PeriodFilter period, StatusFilter status) {
        LocalDate startDate = DashboardDateFilter.from(period);
        var statuses = status.getStatuses().stream().map(Enum::name).toList();

        Double totalRevenue = orderGateway.calculateTotalRevenueFiltered(startDate, statuses);
        Double totalPartsCost = orderGateway.calculateTotalPartsCostFiltered(startDate, statuses);
        Double profitMargin = totalRevenue - totalPartsCost;

        return profitMargin;
    }
}
