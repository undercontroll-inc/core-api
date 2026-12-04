package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.ComponentUsage;
import java.util.List;

public interface GetTopComponentsUseCase {
    List<ComponentUsage> execute(PeriodFilter period, StatusFilter status);
}
