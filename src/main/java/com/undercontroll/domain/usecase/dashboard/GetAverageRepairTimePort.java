package com.undercontroll.domain.usecase.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;

public interface GetAverageRepairTimePort {
    Double execute(PeriodFilter period, StatusFilter status);
}
