package com.undercontroll.domain.usecase.demand.impl;

import com.undercontroll.domain.usecase.demand.CreateDemandPort;
import com.undercontroll.domain.usecase.demand.DemandOutput;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.exception.InvalidDemandException;
import com.undercontroll.domain.repository.ComponentPartRepository;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.domain.gateway.MetricName;
import com.undercontroll.domain.gateway.MetricsGateway;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateDemandImpl implements CreateDemandPort {

    private final DemandRepository demandGateway;
    private final ComponentPartRepository componentGateway;
    private final OrderRepository orderGateway;
    private final MetricsGateway metricsGateway;

    @Override
    public DemandOutput execute(Integer orderId, Input request) {
        if (request.quantity() == null || request.quantity() <= 0) {
            throw new InvalidDemandException("Quantity should be greater than 0 and not null");
        }

        ComponentPart component = componentGateway.findById(request.componentPartId())
                .orElseThrow(() -> new InvalidDemandException("Component not found"));
        Order order = orderGateway.findById(orderId)
                .orElseThrow(() -> new InvalidDemandException("Order not found"));

        Demand demand = Demand.builder()
                .quantity(request.quantity())
                .component(component)
                .order(order)
                .build();

        log.info("Creating demand for component {} in order {} with quantity {}",
                request.componentPartId(),
                orderId,
                request.quantity());

        Demand savedDemand = demandGateway.save(demand);

        metricsGateway.increment(MetricName.DEMAND_CREATED);

        return DemandOutput.from(savedDemand);
    }
}
