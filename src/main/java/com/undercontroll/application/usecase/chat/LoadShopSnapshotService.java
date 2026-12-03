package com.undercontroll.application.usecase.chat;

import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.domain.repository.ComponentPartRepository;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.application.port.out.ShopSnapshotLoader;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.chat.ShopSnapshot;
import com.undercontroll.domain.model.chat.ShopSnapshotFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LoadShopSnapshotService implements ShopSnapshotLoader {

    private final OrderRepository orderGateway;
    private final ComponentPartRepository componentGateway;
    private final DemandRepository demandGateway;
    private final AnnouncementRepository announcementGateway;

    @Override
    @Cacheable(value = "anaShopSnapshot", key = "'current'")
    public ShopSnapshot load() {
        List<Order> orders = new ArrayList<>();
        orders.addAll(orderGateway.findOpenRepairs(ShopSnapshotFactory.OPEN_LIMIT));
        orders.addAll(orderGateway.findReadyForPickup(ShopSnapshotFactory.PICKUP_LIMIT));
        return ShopSnapshotFactory.from(
                orders,
                componentGateway.findLowStock(
                        ShopSnapshotFactory.LOW_STOCK_MAX,
                        ShopSnapshotFactory.STOCK_LIMIT
                ),
                demandGateway.findRecent(ShopSnapshotFactory.DEMAND_LIMIT),
                announcementGateway.findLastAnnouncement().orElse(null),
                orderGateway.countByStatusIn(OrderStatus.ONGOING),
                orderGateway.countByStatusIn(List.of(OrderStatus.READY_FOR_PICKUP)),
                LocalDateTime.now(ZoneOffset.UTC)
        );
    }
}
