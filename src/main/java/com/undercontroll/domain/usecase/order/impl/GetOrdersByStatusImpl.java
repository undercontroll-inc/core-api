package com.undercontroll.domain.usecase.order.impl;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.dashboard.StatusCount;
import com.undercontroll.domain.usecase.dashboard.DashboardDateFilter;
import com.undercontroll.domain.usecase.order.GetOrdersByStatusPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetOrdersByStatusImpl implements GetOrdersByStatusPort {

    private final OrderRepository orderGateway;

    @Override
    public List<StatusCount> execute(PeriodFilter period) {
        LocalDate startDate = DashboardDateFilter.from(period);

        return orderGateway.getOrdersByStatus(startDate);
    }
}
