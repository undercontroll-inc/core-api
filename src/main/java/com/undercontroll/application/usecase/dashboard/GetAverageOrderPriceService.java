package com.undercontroll.application.usecase.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.DashboardDateFilter;
import com.undercontroll.application.port.in.dashboard.GetAverageOrderPriceUseCase;
import com.undercontroll.application.port.out.DashboardReadGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GetAverageOrderPriceService implements GetAverageOrderPriceUseCase {

    private final DashboardReadGateway orderGateway;

    @Override
    public Double execute(PeriodFilter period, StatusFilter status) {
        LocalDate startDate = DashboardDateFilter.from(period);
        var statusStrings = status.getStatuses().stream()
                .map(Enum::name)
                .toList();

        Double averagePrice = orderGateway.calculateAverageOrderPriceFiltered(startDate, statusStrings);

        return averagePrice;
    }
}
