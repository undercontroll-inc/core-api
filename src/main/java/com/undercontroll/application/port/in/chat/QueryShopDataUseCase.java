package com.undercontroll.application.port.in.chat;

import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderStatus;
import java.util.List;
import java.util.Optional;

public interface QueryShopDataUseCase {
    Optional<Order> order(Integer id);
    PaginatedResult<Order> orders(List<OrderStatus> statuses, int page, int limit);
    List<ComponentPart> parts(String name, String category, int limit);
    Optional<Announcement> latestAnnouncement();
}
