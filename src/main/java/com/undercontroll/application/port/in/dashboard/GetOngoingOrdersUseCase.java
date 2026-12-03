package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;

public interface GetOngoingOrdersUseCase {
    Double execute(PeriodFilter period);
}
