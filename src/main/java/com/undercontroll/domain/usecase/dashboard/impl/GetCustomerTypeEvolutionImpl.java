package com.undercontroll.domain.usecase.dashboard.impl;

import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.dashboard.CustomerTypePoint;
import com.undercontroll.domain.usecase.dashboard.DashboardDateFilter;
import com.undercontroll.domain.usecase.dashboard.GetCustomerTypeEvolutionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetCustomerTypeEvolutionImpl implements GetCustomerTypeEvolutionPort {

    private final OrderRepository orderGateway;

    @Override
    public List<CustomerTypePoint> execute(PeriodFilter period, StatusFilter status) {
        LocalDate startDate = DashboardDateFilter.from(period);
        List<String> statuses = status.getStatuses().stream()
                .map(OrderStatus::name)
                .toList();

        return orderGateway.getCustomerTypeEvolution(startDate, statuses);
    }
}
