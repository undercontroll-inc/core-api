package com.undercontroll.application.usecase.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.dashboard.GetProfitMarginUseCase;
import com.undercontroll.application.port.out.DashboardReadGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GetProfitMarginService implements GetProfitMarginUseCase {

    private final DashboardReadGateway orderGateway;

    @Override
    public Double execute(PeriodFilter period, StatusFilter status) {
        LocalDate startDate = DashboardDateFilter.from(period);
        var statuses = status.getStatuses().stream().map(Enum::name).toList();

        Double totalRevenue = orderGateway.calculateTotalRevenueFiltered(startDate, statuses);
        Double totalPartsCost = orderGateway.calculateTotalPartsCostFiltered(startDate, statuses);
        Double profitMargin = totalRevenue - totalPartsCost;

        return profitMargin;
    }
}
