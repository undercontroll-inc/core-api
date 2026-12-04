package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.event.OrderBudgetDecidedEvent;
import com.undercontroll.domain.model.event.OrderStatusChangedEvent;

public interface OrderEventPublisherGateway {

    void statusChanged(OrderStatusChangedEvent event);

    void budgetDecided(OrderBudgetDecidedEvent event);
}
