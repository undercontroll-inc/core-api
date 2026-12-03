package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.demand.CreateDemandCommand;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.OrderPartInput;
import com.undercontroll.application.dto.order.UpdateOrderAppliance;
import com.undercontroll.application.dto.order.UpdateOrderCommand;
import com.undercontroll.application.dto.orderitem.UpdateOrderItemCommand;
import com.undercontroll.application.port.in.demand.CreateDemandUseCase;
import com.undercontroll.application.port.in.order.UpdateOrderUseCase;
import com.undercontroll.application.port.in.orderitem.UpdateOrderItemUseCase;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.domain.exception.InvalidUpdateOrderException;
import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.repository.DemandRepository;
import com.undercontroll.domain.repository.OrderRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateOrderService implements UpdateOrderUseCase {

    private final OrderRepository orderGateway;
    private final MetricsGateway metricsGateway;
    private final UpdateOrderItemUseCase updateOrderItemPort;
    private final DemandRepository demandGateway;
    private final CreateDemandUseCase createDemandPort;
    private final OrderDetailsAssembler orderDetailsAssembler;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"orders", "ordersByUser", "order", "orderParts", "dashboardMetrics"}, allEntries = true)
    public OrderOutput execute(Integer orderId, UpdateOrderCommand request) {
        try {
            log.info("Updating order {}", orderId);

            validateUpdateOrder(orderId);

            Order order = orderGateway.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Could not found the order while updating."));

            if (request.customerDescription() != null) {
                order.setCustomerDescription(request.customerDescription());
            }
            if (request.technicalDescription() != null) {
                order.setTechnicalDescription(request.technicalDescription());
            }
            applyAppliances(order, orderId, request.appliances());
            applyParts(order, request.parts());

            orderGateway.save(order);
            Order updated = orderGateway.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Could not found the order while updating."));
            updated.recalculateTotal();
            Order saved = orderGateway.save(updated);
            log.info("Order {} updated successfully total={}", orderId, saved.getTotal());
            return orderDetailsAssembler.detail(orderGateway.findById(orderId).orElse(saved), true);
        } catch (Exception e) {
            metricsGateway.increment(MetricName.ORDER_UPDATE_FAILED);
            throw e;
        }
    }

    private void applyAppliances(Order order, Integer orderId, List<UpdateOrderAppliance> appliances) {
        if (appliances == null) {
            return;
        }
        for (UpdateOrderAppliance dto : appliances) {
            if (dto.id() != null) {
                updateOrderItemPort.execute(orderId, dto.id(), new UpdateOrderItemCommand(
                        null,
                        dto.laborValue(),
                        dto.volt(),
                        dto.series(),
                        dto.type(),
                        dto.brand(),
                        dto.model(),
                        null
                ));
            } else {
                order.addOrderItem(OrderItem.builder()
                        .type(dto.type())
                        .brand(dto.brand())
                        .model(dto.model())
                        .volt(dto.volt())
                        .series(dto.series())
                        .laborValue(dto.laborValue() != null ? dto.laborValue() : 0.0)
                        .build());
            }
        }
    }

    private void applyParts(Order order, List<OrderPartInput> parts) {
        if (parts == null) {
            return;
        }
        for (OrderPartInput part : parts) {
            if (part.componentId() == null) {
                continue;
            }
            Optional<Demand> existing = demandGateway.findByOrderAndComponentId(order, part.componentId());
            boolean keep = part.quantity() != null && part.quantity() > 0;
            if (existing.isPresent() && keep) {
                Demand demand = existing.get();
                demand.setQuantity(part.quantity().longValue());
                demandGateway.save(demand);
            } else if (existing.isPresent()) {
                demandGateway.deleteById(existing.get().getId());
            } else if (keep) {
                createDemandPort.execute(order.getId(), new CreateDemandCommand(
                        part.componentId(),
                        part.quantity().longValue()
                ));
            }
        }
    }

    private void validateUpdateOrder(Integer id) {
        if (id == null || id <= 0) {
            throw new InvalidUpdateOrderException("Order id cannot be null for the update");
        }
    }
}
