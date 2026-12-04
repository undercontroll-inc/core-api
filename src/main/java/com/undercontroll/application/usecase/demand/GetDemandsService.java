package com.undercontroll.application.usecase.demand;

import com.undercontroll.application.dto.demand.DemandOutput;
import com.undercontroll.application.port.in.demand.GetDemandsUseCase;
import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.exception.InvalidDemandException;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetDemandsService implements GetDemandsUseCase {

    private final DemandRepository demandGateway;
    private final OrderRepository orderGateway;

    @Override
    public List<DemandOutput> execute(Integer orderId, Integer componentId) {
        Order order = orderGateway.findById(orderId)
                .orElseThrow(() -> new InvalidDemandException("Order not found with id: " + orderId));

        List<Demand> demands = componentId == null
                ? demandGateway.findByOrder(order)
                : demandGateway.findByOrderAndComponentId(order, componentId).stream().toList();

        return demands.stream()
                .map(DemandOutput::from)
                .toList();
    }
}
