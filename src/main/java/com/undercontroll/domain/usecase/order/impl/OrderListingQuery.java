package com.undercontroll.domain.usecase.order.impl;

import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.domain.usecase.order.GetOrdersPort;
import com.undercontroll.domain.usecase.order.OrderOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderListingQuery {

    private final OrderRepository orderGateway;
    private final ShopProfile shopProfile;

    @Cacheable(value = "orders", key = "#userId + '-' + #page + '-' + #size + '-' + #includeTechnical")
    public GetOrdersPort.Output list(Integer userId, Integer page, Integer size, boolean includeTechnical) {
        if (userId != null) {
            log.debug("Fetching orders for userId: {}", userId);

            List<OrderOutput> orders = orderGateway.findByUserId(userId).stream()
                    .map(order -> OrderOutput.from(order, includeTechnical, shopProfile))
                    .collect(Collectors.toCollection(ArrayList::new));

            return new GetOrdersPort.Output(orders, orders.size(), 1, 0, orders.size());
        }

        log.debug("Fetching all orders");

        PaginatedResult<Order> result = orderGateway.findAllPaginated(page, size);

        List<OrderOutput> enrichedOrders = result.content().stream()
                .map(order -> OrderOutput.from(order, includeTechnical, shopProfile))
                .collect(Collectors.toCollection(ArrayList::new));

        int totalPages = size > 0
                ? (int) Math.ceil((double) result.totalElements() / size)
                : 0;

        return new GetOrdersPort.Output(enrichedOrders, result.totalElements(), totalPages, page, size);
    }
}
