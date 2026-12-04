package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import com.undercontroll.application.dto.dashboard.StatusCount;
import java.util.List;

public interface GetOrdersByStatusUseCase {
    List<StatusCount> execute(PeriodFilter period);
}
