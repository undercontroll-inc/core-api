package com.undercontroll.application.usecase.order;

import com.undercontroll.application.port.in.order.GetOrderByIdUseCase;
import com.undercontroll.application.dto.order.OrderOutput;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetOrderByIdService implements GetOrderByIdUseCase {

    private final OrderAccess orderAccess;
    private final OrderDetailsAssembler orderDetailsAssembler;

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderOutput> execute(Integer orderId) {
        boolean includeTechnical = orderAccess.administrator();
        return orderAccess.findVisible(orderId)
                .map(order -> orderDetailsAssembler.detail(order, includeTechnical));
    }
}
