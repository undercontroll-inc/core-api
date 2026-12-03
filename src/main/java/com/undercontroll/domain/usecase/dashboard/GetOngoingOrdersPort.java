package com.undercontroll.domain.usecase.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;

public interface GetOngoingOrdersPort {
    Double execute(PeriodFilter period);
}
