package com.undercontroll.application.usecase.transaction;

import com.undercontroll.application.dto.dashboard.ApplianceCount;
import com.undercontroll.application.dto.dashboard.ComponentUsage;
import com.undercontroll.application.dto.dashboard.CustomerTypePoint;
import com.undercontroll.application.dto.dashboard.RevenuePoint;
import com.undercontroll.application.dto.dashboard.StatusCount;
import com.undercontroll.application.port.out.DashboardReadGateway;
import java.time.LocalDate;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class DashboardReadTransactions implements DashboardReadGateway {
    private final DashboardReadGateway operations;

    public DashboardReadTransactions(DashboardReadGateway operations) {
        this.operations = operations;
    }

    @Override
    public Double calculateTotalRevenueFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateTotalRevenueFiltered(startDate, statuses);
    }

    @Override
    public Double calculateTotalPartsCostFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateTotalPartsCostFiltered(startDate, statuses);
    }

    @Override
    public Double calculateAverageOrderPriceFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateAverageOrderPriceFiltered(startDate, statuses);
    }

    @Override
    public Long countOngoingOrdersFiltered(LocalDate startDate, List<String> statuses) {
        return operations.countOngoingOrdersFiltered(startDate, statuses);
    }

    @Override
    public Double calculateAverageRepairTimeFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateAverageRepairTimeFiltered(startDate, statuses);
    }

    @Override
    public List<RevenuePoint> getRevenueEvolution(LocalDate startDate, List<String> statuses) {
        return operations.getRevenueEvolution(startDate, statuses);
    }

    @Override
    public List<CustomerTypePoint> getCustomerTypeEvolution(LocalDate startDate, List<String> statuses) {
        return operations.getCustomerTypeEvolution(startDate, statuses);
    }

    @Override
    public List<StatusCount> getOrdersByStatus(LocalDate startDate) {
        return operations.getOrdersByStatus(startDate);
    }

    @Override
    public List<ApplianceCount> getTopAppliances(LocalDate startDate, List<String> statuses) {
        return operations.getTopAppliances(startDate, statuses);
    }

    @Override
    public List<ComponentUsage> getTopComponents(LocalDate startDate, List<String> statuses) {
        return operations.getTopComponents(startDate, statuses);
    }
}
