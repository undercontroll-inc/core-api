package com.undercontroll.infrastructure.messaging;

import com.undercontroll.domain.model.event.OrderBudgetDecidedEvent;
import com.undercontroll.domain.model.event.OrderStatusChangedEvent;
import com.undercontroll.application.port.out.NotificationGateway;
import com.undercontroll.application.port.out.OrderEventPublisherGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class AfterCommitOrderEventPublisherAdapter implements OrderEventPublisherGateway {

    private final NotificationGateway notificationGateway;

    @Override
    public void statusChanged(OrderStatusChangedEvent event) {
        afterCommit(() -> {
            log.atInfo().addKeyValue("event", "order.status_changed").addKeyValue("orderId", event.orderId())
                    .addKeyValue("from", event.from()).addKeyValue("to", event.to()).log("Order status changed");
            notificationGateway.handleOrderStatusChanged(event);
        });
    }

    @Override
    public void budgetDecided(OrderBudgetDecidedEvent event) {
        afterCommit(() -> notificationGateway.handleOrderBudgetDecided(event));
    }

    private void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            run(action);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                run(action);
            }
        });
    }

    private static void run(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            log.warn("Order event publish failed cause={}", ex.toString());
        }
    }
}
