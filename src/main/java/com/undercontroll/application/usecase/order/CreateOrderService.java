package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.demand.CreateDemandCommand;
import com.undercontroll.application.dto.order.CreateOrderCommand;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.OrderPartInput;
import com.undercontroll.application.port.in.demand.CreateDemandUseCase;
import com.undercontroll.application.port.in.order.CreateOrderUseCase;
import com.undercontroll.application.port.out.CurrentUserAdminPort;
import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.StockManagementGateway;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.repository.UserRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepository orderGateway;
    private final UserRepository userGateway;
    private final StockManagementGateway stockManagementGateway;
    private final CreateDemandUseCase createDemandPort;
    private final MetricsGateway metricsGateway;
    private final CurrentUserAdminPort currentUserAdminPort;
    private final ShopProfile shopProfile;
    private final OrderDetailsAssembler orderDetailsAssembler;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"orders", "ordersByUser", "order", "orderParts", "dashboardMetrics"}, allEntries = true)
    public OrderOutput execute(CreateOrderCommand request) {
        long startTime = System.currentTimeMillis();
        log.info("Creating new order for user {}", request.userId());

        LocalDate completedFormatted = formatOrderDate(request.deadline());
        LocalDate receivedFormatted = formatOrderDate(request.receivedAt());

        Map<Integer, ComponentPart> validatedComponents = new HashMap<>();
        double partsTotal = 0.0;

        for (OrderPartInput part : request.parts()) {
            ComponentPart component = stockManagementGateway.findComponentById(part.componentId())
                    .orElseThrow(() -> new RuntimeException("Component not found"));
            stockManagementGateway.validateStockAvailability(component, part.quantity());

            validatedComponents.put(part.componentId(), component);
            partsTotal += part.quantity() * component.getPrice();
        }

        List<OrderItem> orderItems = new ArrayList<>();
        Double laborTotal = 0.0;

        for (var appliance : request.appliances()) {
            Double labor = appliance.laborValue() == null ? 0.0 : appliance.laborValue();
            orderItems.add(OrderItem.builder()
                    .brand(appliance.brand())
                    .model(appliance.model())
                    .type(appliance.type())
                    .volt(appliance.voltage())
                    .series(appliance.serial())
                    .laborValue(labor)
                    .build());
            laborTotal += labor;
        }

        User user = userGateway.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double total = partsTotal + laborTotal - (request.discount() == null ? 0.0 : request.discount());

        Order order = Order.builder()
                .orderItems(orderItems)
                .status(OrderStatus.RECEIVED)
                .user(user)
                .discount(request.discount())
                .date(null)
                .store(shopProfile.name())
                .nf(request.nf())
                .fabricGuarantee(request.fabricGuarantee())
                .received_at(receivedFormatted)
                .customerDescription(request.customerDescription())
                .technicalDescription(currentUserAdminPort.isAdministrator() ? request.technicalDescription() : null)
                .returnGuarantee(request.returnGuarantee())
                .deadline(completedFormatted)
                .total(total)
                .build();

        Order savedOrder = orderGateway.save(order);

        log.info("Order {} created successfully", savedOrder.getId());

        for (OrderPartInput part : request.parts()) {
            ComponentPart component = validatedComponents.get(part.componentId());

            createDemandPort.execute(savedOrder.getId(), new CreateDemandCommand(
                    component.getId(),
                    Long.valueOf(part.quantity())
            ));

            stockManagementGateway.decreaseStock(component.getId(), part.quantity());
        }

        metricsGateway.increment(MetricName.ORDER_CREATED);
        metricsGateway.recordOrderProcessingTime(startTime);

        log.info("Order {} created with {} demands", savedOrder.getId(), request.parts().size());

        Order finalOrder = orderGateway.findById(savedOrder.getId()).orElse(savedOrder);
        return orderDetailsAssembler.summary(finalOrder, currentUserAdminPort.isAdministrator());
    }

    private LocalDate formatOrderDate(String dateStr) {
        if (dateStr == null) return null;
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return LocalDate.parse(dateStr);
        }
    }
}
