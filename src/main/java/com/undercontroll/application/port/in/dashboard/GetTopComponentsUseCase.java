package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.model.dashboard.ComponentUsage;
import java.util.List;

public interface GetTopComponentsUseCase {
    List<ComponentUsage> execute(PeriodFilter period, StatusFilter status);
}
