package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.PublicOrderView;
import com.undercontroll.application.port.in.order.DecidePublicOrderUseCase;
import com.undercontroll.domain.exception.InvalidOrderTransitionException;
import com.undercontroll.domain.exception.OrderConcurrentUpdateException;
import com.undercontroll.application.dto.order.ApprovalDecision;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderActor;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DecidePublicOrderService implements DecidePublicOrderUseCase {

    private final GetPublicOrderService orders;
    private final OrderLifecycleService lifecycle;

    @Override
    public PublicOrderView execute(String token, ApprovalDecision decision) {
        Order order = orders.find(token);
        if (decision == ApprovalDecision.APPROVED || decision == ApprovalDecision.DECLINED) {
            try {
                lifecycle.decide(order.getId(), decision.toDomain(), OrderActor.CUSTOMER_LINK, null);
            } catch (InvalidOrderTransitionException | OrderConcurrentUpdateException ex) {
                log.info("Public decision not applied orderId={} decision={} cause={}", order.getId(), decision, ex.getMessage());
            }
        }
        return orders.execute(token);
    }
}
