package com.undercontroll.application.usecase.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.dashboard.GetOngoingOrdersUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetOngoingOrdersService implements GetOngoingOrdersUseCase {

    private final OrderRepository orderGateway;

    @Override
    public Double execute(PeriodFilter period) {
        LocalDate startDate = DashboardDateFilter.from(period);
        List<String> statuses = StatusFilter.ONGOING.getStatuses().stream()
                .map(OrderStatus::name)
                .toList();
        Long count = orderGateway.countOngoingOrdersFiltered(startDate, statuses);
        return count.doubleValue();
    }
}
