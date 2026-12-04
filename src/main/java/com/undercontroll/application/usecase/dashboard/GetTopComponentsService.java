package com.undercontroll.application.usecase.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.port.out.DashboardReadGateway;
import com.undercontroll.application.dto.dashboard.ComponentUsage;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.dashboard.GetTopComponentsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetTopComponentsService implements GetTopComponentsUseCase {

    private final DashboardReadGateway orderGateway;

    @Override
    public List<ComponentUsage> execute(PeriodFilter period, StatusFilter status) {
        LocalDate startDate = DashboardDateFilter.from(period);
        List<String> statuses = status.getStatuses().stream()
                .map(OrderStatus::name)
                .toList();

        return orderGateway.getTopComponents(startDate, statuses);
    }
}
