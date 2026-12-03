package com.undercontroll.domain.usecase.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;

public interface GetAverageOrderPricePort {
    Double execute(PeriodFilter period, StatusFilter status);
}
