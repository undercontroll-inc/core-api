package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;

public interface GetTotalRevenueUseCase {
    Double execute(PeriodFilter period, StatusFilter status);
}
