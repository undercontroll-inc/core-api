package com.undercontroll.application.port.out;

import com.undercontroll.application.dto.dashboard.ApplianceCount;
import com.undercontroll.application.dto.dashboard.ComponentUsage;
import com.undercontroll.application.dto.dashboard.CustomerTypePoint;
import com.undercontroll.application.dto.dashboard.RevenuePoint;
import com.undercontroll.application.dto.dashboard.StatusCount;
import java.time.LocalDate;
import java.util.List;

public interface DashboardReadGateway {
    Double calculateTotalRevenueFiltered(LocalDate startDate, List<String> statuses);

    Double calculateTotalPartsCostFiltered(LocalDate startDate, List<String> statuses);

    Double calculateAverageOrderPriceFiltered(LocalDate startDate, List<String> statuses);

    Long countOngoingOrdersFiltered(LocalDate startDate, List<String> statuses);

    Double calculateAverageRepairTimeFiltered(LocalDate startDate, List<String> statuses);

    List<RevenuePoint> getRevenueEvolution(LocalDate startDate, List<String> statuses);

    List<CustomerTypePoint> getCustomerTypeEvolution(LocalDate startDate, List<String> statuses);

    List<StatusCount> getOrdersByStatus(LocalDate startDate);

    List<ApplianceCount> getTopAppliances(LocalDate startDate, List<String> statuses);

    List<ComponentUsage> getTopComponents(LocalDate startDate, List<String> statuses);
}
