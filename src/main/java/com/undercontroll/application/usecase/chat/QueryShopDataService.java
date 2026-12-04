package com.undercontroll.application.usecase.chat;

import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderStatus;
import java.util.List;
import java.util.Optional;
import com.undercontroll.application.port.in.chat.QueryShopDataUseCase;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.repository.ComponentPartRepository;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QueryShopDataService implements QueryShopDataUseCase {
    private final OrderRepository orders;
    private final ComponentPartRepository components;
    private final AnnouncementRepository announcements;

    @Override
    public Optional<Order> order(Integer id) {
        return orders.findDetailById(id);
    }

    @Override
    public PaginatedResult<Order> orders(List<OrderStatus> statuses, int page, int limit) {
        return orders.findPageByStatusIn(statuses, page, limit);
    }

    @Override
    public List<ComponentPart> parts(String name, String category, int limit) {
        if (name != null && !name.isBlank()) return components.searchByName(name, limit);
        if (category != null && !category.isBlank()) return components.searchByCategory(category, limit);
        return components.findLowestStock(limit);
    }

    @Override
    public Optional<Announcement> latestAnnouncement() {
        return announcements.findLastAnnouncement();
    }
}
