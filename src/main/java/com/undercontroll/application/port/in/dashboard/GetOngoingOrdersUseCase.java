package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;

public interface GetOngoingOrdersUseCase {
    Double execute(PeriodFilter period);
}
