package com.undercontroll.domain.gateway;

import com.undercontroll.domain.model.event.OrderBudgetDecidedEvent;
import com.undercontroll.domain.model.event.OrderStatusChangedEvent;

public interface OrderEventPublisher {

    void statusChanged(OrderStatusChangedEvent event);

    void budgetDecided(OrderBudgetDecidedEvent event);
}
