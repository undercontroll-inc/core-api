package com.undercontroll.application.usecase.demand;

import com.undercontroll.application.port.in.demand.DeleteAllDemandsByOrderUseCase;
import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteAllDemandsByOrderService implements DeleteAllDemandsByOrderUseCase {

    private final DemandRepository demandGateway;
    private final OrderRepository orderGateway;

    @Override
    public void execute(Integer orderId) {
        Order order = orderGateway.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));
        demandGateway.deleteByOrder(order);
    }
}
