package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.event.OrderBudgetDecidedEvent;
import com.undercontroll.domain.model.event.OrderStatusChangedEvent;
import com.undercontroll.domain.model.event.AnnouncementCreatedEvent;
import com.undercontroll.domain.model.event.UserCreatedEvent;

public interface NotificationGateway {

    void handleAnnouncementCreated(AnnouncementCreatedEvent event);

    void handleUserCreated(UserCreatedEvent event);

    void handleOrderStatusChanged(OrderStatusChangedEvent event);

    void handleOrderBudgetDecided(OrderBudgetDecidedEvent event);

}
