package com.undercontroll.domain.service.chat;

import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.service.text.TextNormalization;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import com.undercontroll.domain.model.chat.StockFact;
import com.undercontroll.domain.model.chat.DemandFact;
import com.undercontroll.domain.model.chat.RepairFact;
import com.undercontroll.domain.model.chat.ShopSnapshot;

public final class ShopSnapshotFactory {

    public static final int OPEN_LIMIT = 5;
    public static final int PICKUP_LIMIT = 3;
    public static final int STOCK_LIMIT = 5;
    public static final int DEMAND_LIMIT = 5;
    public static final long LOW_STOCK_MAX = 5L;

    private static final int APPLIANCE_MAX_LENGTH = 28;

    private ShopSnapshotFactory() {
    }

    public static ShopSnapshot from(
            List<Order> orders,
            List<ComponentPart> parts,
            List<Demand> demands,
            Announcement lastAnnouncement
    ) {
        ShopSnapshot base = build(orders, parts, demands, lastAnnouncement);
        long openTotal = count(orders, OrderStatus.RECEIVED, OrderStatus.AWAITING_APPROVAL, OrderStatus.IN_REPAIR);
        long pickupTotal = count(orders, OrderStatus.READY_FOR_PICKUP);
        return withTotals(base, openTotal, pickupTotal, null);
    }

    public static ShopSnapshot from(
            List<Order> orders,
            List<ComponentPart> parts,
            List<Demand> demands,
            Announcement lastAnnouncement,
            long openTotal,
            long pickupTotal,
            LocalDateTime takenAt
    ) {
        return withTotals(build(orders, parts, demands, lastAnnouncement), openTotal, pickupTotal, takenAt);
    }

    private static ShopSnapshot withTotals(ShopSnapshot base, long openTotal, long pickupTotal, LocalDateTime takenAt) {
        return new ShopSnapshot(
                base.openRepairs(),
                base.readyForPickup(),
                base.lowStockParts(),
                base.pendingParts(),
                base.lastAnnouncementTitle(),
                Math.max(openTotal, base.openRepairs().size()),
                Math.max(pickupTotal, base.readyForPickup().size()),
                takenAt
        );
    }

    private static long count(List<Order> orders, OrderStatus... statuses) {
        if (orders == null) {
            return 0;
        }
        List<OrderStatus> wanted = Arrays.asList(statuses);
        return orders.stream().filter(order -> wanted.contains(order.getStatus())).count();
    }

    private static ShopSnapshot build(
            List<Order> orders,
            List<ComponentPart> parts,
            List<Demand> demands,
            Announcement lastAnnouncement
    ) {
        List<Order> safeOrders = orders == null ? List.of() : orders;
        List<RepairFact> open = safeOrders.stream()
                .filter(order -> order.getStatus() != null && order.getStatus().ongoing())
                .sorted(openRepairOrder())
                .limit(OPEN_LIMIT)
                .map(ShopSnapshotFactory::toRepairFact)
                .toList();
        List<RepairFact> pickup = safeOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.READY_FOR_PICKUP)
                .sorted(pickupOrder())
                .limit(PICKUP_LIMIT)
                .map(ShopSnapshotFactory::toRepairFact)
                .toList();
        List<StockFact> stock = (parts == null ? List.<ComponentPart>of() : parts).stream()
                .filter(part -> part.getQuantity() != null && part.getQuantity() <= LOW_STOCK_MAX)
                .sorted(Comparator.comparing(ComponentPart::getQuantity))
                .limit(STOCK_LIMIT)
                .map(part -> new StockFact(part.getName(), part.getQuantity()))
                .filter(fact -> fact.name() != null && !fact.name().isBlank())
                .toList();
        List<DemandFact> pending = (demands == null ? List.<Demand>of() : demands).stream()
                .map(ShopSnapshotFactory::toDemandFact)
                .filter(Objects::nonNull)
                .limit(DEMAND_LIMIT)
                .toList();
        String announcement = lastAnnouncement == null ? null : TextNormalization.blankToNull(lastAnnouncement.getTitle());
        return new ShopSnapshot(open, pickup, stock, pending, announcement);
    }

    static RepairFact toRepairFact(Order order) {
        return new RepairFact(
                order.getId(),
                order.getUser() == null ? null : order.getUser().fullName(),
                applianceOf(order),
                statusLabel(order.getStatus())
        );
    }

    static DemandFact toDemandFact(Demand demand) {
        if (demand == null || demand.getComponent() == null) {
            return null;
        }
        String name = TextNormalization.blankToNull(demand.getComponent().getName());
        if (name == null) {
            return null;
        }
        Integer orderId = demand.getOrder() == null ? null : demand.getOrder().getId();
        return new DemandFact(name, orderId, demand.getQuantity());
    }

    private static String applianceOf(Order order) {
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return TextNormalization.clip(TextNormalization.blankToNull(order.getCustomerDescription()), APPLIANCE_MAX_LENGTH);
        }
        OrderItem item = order.getOrderItems().getFirst();
        String type = TextNormalization.blankToNull(item.getType());
        String brand = TextNormalization.blankToNull(item.getBrand());
        if (type != null) {
            type = type.toLowerCase(Locale.ROOT);
        }
        if (type != null && brand != null) {
            return TextNormalization.clip(type + " " + brand, APPLIANCE_MAX_LENGTH);
        }
        if (type != null) {
            return TextNormalization.clip(type, APPLIANCE_MAX_LENGTH);
        }
        if (brand != null) {
            return TextNormalization.clip(brand, APPLIANCE_MAX_LENGTH);
        }
        return TextNormalization.clip(TextNormalization.blankToNull(item.getModel()), APPLIANCE_MAX_LENGTH);
    }

    private static String statusLabel(OrderStatus status) {
        if (status == null) {
            return "em andamento";
        }
        return switch (status) {
            case RECEIVED -> RepairFact.NOT_LOOKED_AT;
            case AWAITING_APPROVAL -> "aguardando sua aprovação";
            case IN_REPAIR -> "em conserto";
            case READY_FOR_PICKUP -> "pronto para buscar";
            case DELIVERED -> "entregue";
        };
    }

    private static Comparator<Order> openRepairOrder() {
        return Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(LocalDateTime::compareTo))
                .thenComparing(Order::getId, Comparator.nullsLast(Integer::compareTo));
    }

    private static Comparator<Order> pickupOrder() {
        return Comparator.comparing(Order::getCompletedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Order::getId, Comparator.nullsLast(Comparator.reverseOrder()));
    }
}
