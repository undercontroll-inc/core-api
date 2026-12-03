package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.domain.model.dashboard.ApplianceCount;
import com.undercontroll.domain.model.dashboard.ComponentUsage;
import com.undercontroll.domain.model.dashboard.CustomerTypePoint;
import com.undercontroll.domain.model.dashboard.RevenuePoint;
import com.undercontroll.domain.model.dashboard.StatusCount;
import com.undercontroll.domain.model.market.RepairCatalogRow;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.repository.OrderRepository;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class OrderTransactions implements OrderRepository {

    private final OrderRepository operations;

    public OrderTransactions(OrderRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        return operations.save(order);
    }

    @Override
    public void deleteById(Integer id) {
        operations.deleteById(id);
    }

    @Override
    public Optional<Order> findById(Integer id) {
        return operations.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findByTrackingToken(String token) {
        return operations.findByTrackingToken(token);
    }

    @Override
    public Optional<Order> findDetailById(Integer id) {
        return operations.findDetailById(id);
    }

    @Override
    public List<Order> findAll() {
        return operations.findAll();
    }

    @Override
    public List<Order> findRecent(OrderStatus status, int limit) {
        return operations.findRecent(status, limit);
    }

    @Override
    public List<Order> findOpenRepairs(int limit) {
        return operations.findOpenRepairs(limit);
    }

    @Override
    public List<Order> findReadyForPickup(int limit) {
        return operations.findReadyForPickup(limit);
    }

    @Override
    public long countByStatusIn(Collection<OrderStatus> statuses) {
        return operations.countByStatusIn(statuses);
    }

    @Override
    public PaginatedResult<Order> findPageByStatusIn(Collection<OrderStatus> statuses, int page, int size) {
        return operations.findPageByStatusIn(statuses, page, size);
    }

    @Override
    public PaginatedResult<Order> findAllPaginated(Integer offset, Integer limit) {
        return operations.findAllPaginated(offset, limit);
    }

    @Override
    public List<Order> findByUserId(Integer userId) {
        return operations.findByUserId(userId);
    }

    @Override
    public Optional<Order> findOrderByOrderItemId(Integer orderItemId) {
        return operations.findOrderByOrderItemId(orderItemId);
    }

    @Override
    public Double calculateTotalRevenueFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateTotalRevenueFiltered(startDate, statuses);
    }

    @Override
    public Double calculateTotalPartsCostFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateTotalPartsCostFiltered(startDate, statuses);
    }

    @Override
    public Double calculateAverageOrderPriceFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateAverageOrderPriceFiltered(startDate, statuses);
    }

    @Override
    public Long countOngoingOrdersFiltered(LocalDate startDate, List<String> statuses) {
        return operations.countOngoingOrdersFiltered(startDate, statuses);
    }

    @Override
    public Double calculateAverageRepairTimeFiltered(LocalDate startDate, List<String> statuses) {
        return operations.calculateAverageRepairTimeFiltered(startDate, statuses);
    }

    @Override
    public List<RevenuePoint> getRevenueEvolution(LocalDate startDate, List<String> statuses) {
        return operations.getRevenueEvolution(startDate, statuses);
    }

    @Override
    public List<CustomerTypePoint> getCustomerTypeEvolution(LocalDate startDate, List<String> statuses) {
        return operations.getCustomerTypeEvolution(startDate, statuses);
    }

    @Override
    public List<StatusCount> getOrdersByStatus(LocalDate startDate) {
        return operations.getOrdersByStatus(startDate);
    }

    @Override
    public List<ApplianceCount> getTopAppliances(LocalDate startDate, List<String> statuses) {
        return operations.getTopAppliances(startDate, statuses);
    }

    @Override
    public List<ComponentUsage> getTopComponents(LocalDate startDate, List<String> statuses) {
        return operations.getTopComponents(startDate, statuses);
    }

    @Override
    public List<RepairCatalogRow> getRepairCatalog(LocalDate startDate) {
        return operations.getRepairCatalog(startDate);
    }
}
