package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.model.dashboard.PeriodFilter;
import com.undercontroll.domain.model.dashboard.StatusCount;
import java.util.List;

public interface GetOrdersByStatusUseCase {
    List<StatusCount> execute(PeriodFilter period);
}
