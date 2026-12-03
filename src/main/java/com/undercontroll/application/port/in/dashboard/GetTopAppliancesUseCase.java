package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.model.dashboard.ApplianceCount;
import java.util.List;

public interface GetTopAppliancesUseCase {
    List<ApplianceCount> execute(PeriodFilter period, StatusFilter status);
}
