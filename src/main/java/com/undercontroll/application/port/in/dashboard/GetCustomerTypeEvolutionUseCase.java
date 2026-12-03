package com.undercontroll.application.port.in.dashboard;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusFilter;
import com.undercontroll.domain.model.dashboard.CustomerTypePoint;
import java.util.List;

public interface GetCustomerTypeEvolutionUseCase {
    List<CustomerTypePoint> execute(PeriodFilter period, StatusFilter status);
}
