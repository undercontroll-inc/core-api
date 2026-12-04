package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.presentation.rest.response.dashboard.CustomerTypeResponseDataPoint;
import com.undercontroll.presentation.rest.response.dashboard.OrdersByStatusResponseStatusCount;
import com.undercontroll.presentation.rest.response.dashboard.RevenueEvolutionResponseDataPoint;
import com.undercontroll.presentation.rest.response.dashboard.TopAppliancesResponseApplianceCount;
import com.undercontroll.presentation.rest.response.dashboard.TopComponentsResponseComponentUsage;
import com.undercontroll.application.dto.dashboard.ApplianceCount;
import com.undercontroll.application.dto.dashboard.ComponentUsage;
import com.undercontroll.application.dto.dashboard.CustomerTypePoint;
import com.undercontroll.application.dto.dashboard.RevenuePoint;
import com.undercontroll.application.dto.dashboard.StatusCount;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DashboardDtoMapper {

    List<RevenueEvolutionResponseDataPoint> toRevenuePoints(List<RevenuePoint> points);

    List<CustomerTypeResponseDataPoint> toCustomerTypePoints(List<CustomerTypePoint> points);

    List<OrdersByStatusResponseStatusCount> toStatusCounts(List<StatusCount> counts);

    List<TopAppliancesResponseApplianceCount> toApplianceCounts(List<ApplianceCount> counts);

    List<TopComponentsResponseComponentUsage> toComponentUsages(List<ComponentUsage> usages);
}
