package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;

public interface GetProfitMarginUseCase {
    Double execute(PeriodFilter period, StatusFilter status);
}
