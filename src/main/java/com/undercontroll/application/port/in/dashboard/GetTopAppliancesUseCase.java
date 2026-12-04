package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.ApplianceCount;
import java.util.List;

public interface GetTopAppliancesUseCase {
    List<ApplianceCount> execute(PeriodFilter period, StatusFilter status);
}
