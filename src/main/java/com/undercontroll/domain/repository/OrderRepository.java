package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.domain.model.market.RepairCatalogRow;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    void deleteById(Integer id);

    Optional<Order> findById(Integer id);

    Optional<Order> findByTrackingToken(String token);

    List<Order> findAll();

    List<Order> findRecent(OrderStatus status, int limit);

    List<Order> findOpenRepairs(int limit);

    List<Order> findReadyForPickup(int limit);

    Optional<Order> findDetailById(Integer id);

    long countByStatusIn(Collection<OrderStatus> statuses);

    PaginatedResult<Order> findPageByStatusIn(Collection<OrderStatus> statuses, int page, int size);

    PaginatedResult<Order> findAllPaginated(Integer offset, Integer limit);

    List<Order> findByUserId(Integer userId);

    Optional<Order> findOrderByOrderItemId(Integer orderItemId);

    List<RepairCatalogRow> getRepairCatalog(LocalDate startDate);

}
