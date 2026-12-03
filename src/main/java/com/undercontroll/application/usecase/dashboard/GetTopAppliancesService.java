package com.undercontroll.application.usecase.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.dashboard.ApplianceCount;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.dashboard.GetTopAppliancesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetTopAppliancesService implements GetTopAppliancesUseCase {

    private final OrderRepository orderGateway;

    @Override
    public List<ApplianceCount> execute(PeriodFilter period, StatusFilter status) {
        LocalDate startDate = DashboardDateFilter.from(period);
        List<String> statuses = status.getStatuses().stream()
                .map(OrderStatus::name)
                .toList();

        return orderGateway.getTopAppliances(startDate, statuses);
    }
}
