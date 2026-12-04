package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.port.out.DashboardReadGateway;
import com.undercontroll.application.dto.dashboard.StatusCount;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.order.GetOrdersByStatusUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetOrdersByStatusService implements GetOrdersByStatusUseCase {

    private final DashboardReadGateway orderGateway;

    @Override
    public List<StatusCount> execute(PeriodFilter period) {
        LocalDate startDate = DashboardDateFilter.from(period);

        return orderGateway.getOrdersByStatus(startDate);
    }
}
