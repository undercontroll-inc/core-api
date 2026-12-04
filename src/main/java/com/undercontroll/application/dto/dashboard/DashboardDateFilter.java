package com.undercontroll.application.dto.dashboard;

import com.undercontroll.application.dto.dashboard.PeriodFilter;
import java.time.LocalDate;

public final class DashboardDateFilter {

    private DashboardDateFilter() {}

    public static LocalDate from(PeriodFilter period) {
        if (period == null || period == PeriodFilter.ALL) return null;
        return period.getDays() != null ? LocalDate.now().minusDays(period.getDays()) : null;
    }
}
