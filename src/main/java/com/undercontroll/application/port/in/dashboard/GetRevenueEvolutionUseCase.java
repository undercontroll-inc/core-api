package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.RevenuePoint;
import java.util.List;

public interface GetRevenueEvolutionUseCase {
    List<RevenuePoint> execute(PeriodFilter period, StatusFilter status);
}
