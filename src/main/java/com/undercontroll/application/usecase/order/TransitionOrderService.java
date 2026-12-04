package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.TransitionOrderCommand;
import com.undercontroll.application.port.in.order.TransitionOrderUseCase;
import com.undercontroll.domain.exception.InvalidOrderTransitionException;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransitionOrderService implements TransitionOrderUseCase {

    private final OrderLifecycleService lifecycle;
    private final OrderDetailsAssembler assembler;
    private final OrderRepository orderGateway;

    @Override
    public OrderOutput execute(TransitionOrderCommand input) {
        if (input.to() == null) {
            throw new InvalidOrderTransitionException("Informe o novo status em 'to'");
        }
        Order order = lifecycle.transition(input.orderId(), input.to().toDomain(), input.outcome() == null ? null : input.outcome().toDomain(), OrderActor.SHOP, input.note());
        return assembler.detail(orderGateway.findById(order.getId()).orElse(order), true);
    }
}
