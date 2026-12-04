package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.DecideOrderBudgetCommand;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.port.in.order.DecideOrderBudgetUseCase;
import com.undercontroll.domain.exception.InvalidOrderTransitionException;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DecideOrderBudgetService implements DecideOrderBudgetUseCase {

    private final OrderLifecycleService lifecycle;
    private final OrderDetailsAssembler assembler;
    private final OrderRepository orderGateway;

    @Override
    public OrderOutput execute(DecideOrderBudgetCommand input) {
        if (input.decision() == null) {
            throw new InvalidOrderTransitionException("Informe a decisão: APPROVED ou DECLINED");
        }
        Order order = lifecycle.decide(input.orderId(), input.decision().toDomain(), OrderActor.SHOP, input.note());
        return assembler.detail(orderGateway.findById(order.getId()).orElse(order), true);
    }
}
