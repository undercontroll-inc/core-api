package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.model.dashboard.RevenuePoint;
import java.util.List;

public interface GetRevenueEvolutionUseCase {
    List<RevenuePoint> execute(PeriodFilter period, StatusFilter status);
}
