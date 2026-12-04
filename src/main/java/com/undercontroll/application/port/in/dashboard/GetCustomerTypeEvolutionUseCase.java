package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusFilter;
import com.undercontroll.application.dto.dashboard.CustomerTypePoint;
import java.util.List;

public interface GetCustomerTypeEvolutionUseCase {
    List<CustomerTypePoint> execute(PeriodFilter period, StatusFilter status);
}
