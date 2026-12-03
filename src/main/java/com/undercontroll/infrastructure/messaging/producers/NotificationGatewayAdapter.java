package com.undercontroll.infrastructure.messaging.producers;

import com.undercontroll.domain.model.event.AnnouncementCreatedEvent;
import com.undercontroll.domain.model.event.UserCreatedEvent;
import com.undercontroll.domain.model.event.OrderBudgetDecidedEvent;
import com.undercontroll.domain.model.event.OrderStatusChangedEvent;
import com.undercontroll.application.port.out.NotificationGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationGatewayAdapter implements NotificationGateway {

    private final RabbitTemplate rabbitTemplate;

    @Value("${spring.rabbitmq.ex.notification}")
    private String notificationExchange;

    @Value("${spring.rabbitmq.routing-key.announcement}")
    private String announcementRoutingKey;

    @Value("${spring.rabbitmq.routing-key.user-created}")
    private String userCreatedRoutingKey;

    @Value("${spring.rabbitmq.routing-key.order-status-changed:order.status.changed}")
    private String orderStatusChangedRoutingKey;

    @Value("${spring.rabbitmq.routing-key.order-budget-decided:order.budget.decided}")
    private String orderBudgetDecidedRoutingKey;

    @Async
    @Override
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", event.orderId());
        data.put("from", event.from() == null ? null : event.from().name());
        data.put("to", event.to().name());
        data.put("outcome", event.outcome() == null ? null : event.outcome().name());
        data.put("actor", event.actor().name());
        data.put("occurredAt", event.occurredAt().toString());
        publish(orderStatusChangedRoutingKey, "ORDER_STATUS_CHANGED", data, event.orderId());
    }

    @Async
    @Override
    public void handleOrderBudgetDecided(OrderBudgetDecidedEvent event) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", event.orderId());
        data.put("decision", event.decision().name());
        data.put("actor", event.actor().name());
        data.put("budgetTotal", event.budgetTotal());
        data.put("occurredAt", event.occurredAt().toString());
        publish(orderBudgetDecidedRoutingKey, "ORDER_BUDGET_DECIDED", data, event.orderId());
    }

    private void publish(String routingKey, String type, Map<String, Object> data, Integer orderId) {
        var payload = Map.of(
                "service", "main-service",
                "type", type,
                "data", data,
                "timestamp", LocalDateTime.now().toString()
        );
        try {
            rabbitTemplate.convertAndSend(notificationExchange, routingKey, payload);
            log.atInfo().addKeyValue("event", "notification.published").addKeyValue("type", type).addKeyValue("orderId", orderId).log("Submitted notification to RabbitMQ");
        } catch (RuntimeException ex) {
            log.atError().addKeyValue("event", "notification.publish_failed").addKeyValue("type", type).addKeyValue("exception", ex.getClass().getSimpleName()).log("RabbitMQ publication failed");
        }
    }

    @Async
    @Override
    public void handleAnnouncementCreated(AnnouncementCreatedEvent event) {
        Integer announcementId = event.announcement().getId();
        var data = Map.of(
                "id", announcementId,
                "title", event.announcement().getTitle(),
                "content", event.announcement().getContent(),
                "type", event.announcement().getType().name(),
                "publishedAt", event.announcement().getPublishedAt().toString(),
                "token", event.token() != null ? event.token() : ""
        );

        var payload = Map.of(
                "service", "main-service",
                "type", "ANNOUNCEMENT_CREATED",
                "data", data,
                "timestamp", LocalDateTime.now().toString()
        );
        try {
            rabbitTemplate.convertAndSend(notificationExchange, announcementRoutingKey, payload);
            log.atInfo().addKeyValue("event", "notification.published").addKeyValue("type", "ANNOUNCEMENT_CREATED").log("Submitted notification to RabbitMQ");
        } catch (RuntimeException ex) {
            log.atError().addKeyValue("event", "notification.publish_failed").addKeyValue("type", "ANNOUNCEMENT_CREATED").addKeyValue("exception", ex.getClass().getSimpleName()).log("RabbitMQ publication failed");
            throw ex;
        }
    }

    @Async
    @Override
    public void handleUserCreated(UserCreatedEvent event) {
        LocalDateTime createdAt = event.createdAt() != null ? event.createdAt() : LocalDateTime.now();

        var data = Map.of(
                "name", event.name() != null ? event.name() : "",
                "email", event.email() != null ? event.email() : "",
                "createdAt", createdAt.toString()
        );

        var payload = Map.of(
                "service", "main-service",
                "type", "USER_CREATED",
                "data", data,
                "timestamp", LocalDateTime.now().toString()
        );

        try {
            rabbitTemplate.convertAndSend(notificationExchange, userCreatedRoutingKey, payload);
            log.atInfo().addKeyValue("event", "notification.published").addKeyValue("type", "USER_CREATED").log("Submitted notification to RabbitMQ");
        } catch (RuntimeException ex) {
            log.atError().addKeyValue("event", "notification.publish_failed").addKeyValue("type", "USER_CREATED").addKeyValue("exception", ex.getClass().getSimpleName()).log("RabbitMQ publication failed");
            throw ex;
        }
    }
}
