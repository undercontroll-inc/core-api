package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class OrderJpaEntityBuilder {
    private Integer id;
    @Setter(AccessLevel.NONE)
    private List<OrderItemJpaEntity> orderItems;
    @Setter(AccessLevel.NONE)
    private boolean orderItemsSet;
    @Setter(AccessLevel.NONE)
    private List<DemandJpaEntity> demands;
    @Setter(AccessLevel.NONE)
    private boolean demandsSet;
    private UserJpaEntity user;
    private OrderStatus status;
    private Double total;
    private Double discount;
    private boolean fabricGuarantee;
    private boolean returnGuarantee;
    private String customerDescription;
    private String technicalDescription;
    private String nf;
    private Date date;
    private String store;
    private LocalDateTime updatedAt;
    private LocalDate received_at;
    private LocalDate deadline;
    private OrderOutcome outcome;
    private Instant completedAt;
    private Instant deliveredAt;
    private String trackingToken;
    private Instant budgetSentAt;
    private Double budgetLaborTotal;
    private Double budgetPartsTotal;
    private Double budgetDiscount;
    private Double budgetTotal;
    private ApprovalDecision approvalDecision;
    private Instant decidedAt;
    private OrderActor decidedVia;
    private Long version;
    private LocalDateTime createdAt;

    OrderJpaEntityBuilder() {}

    public OrderJpaEntityBuilder orderItems(List<OrderItemJpaEntity> value) {
        orderItems = value;
        orderItemsSet = true;
        return this;
    }

    public OrderJpaEntityBuilder demands(List<DemandJpaEntity> value) {
        demands = value;
        demandsSet = true;
        return this;
    }

    public OrderJpaEntity build() {
        return new OrderJpaEntity(
                id,
                orderItemsSet ? orderItems : new ArrayList<>(),
                demandsSet ? demands : new ArrayList<>(),
                user,
                status,
                total,
                discount,
                fabricGuarantee,
                returnGuarantee,
                customerDescription,
                technicalDescription,
                nf,
                date,
                store,
                updatedAt,
                received_at,
                deadline,
                outcome,
                completedAt,
                deliveredAt,
                trackingToken,
                budgetSentAt,
                budgetLaborTotal,
                budgetPartsTotal,
                budgetDiscount,
                budgetTotal,
                approvalDecision,
                decidedAt,
                decidedVia,
                version,
                createdAt);
    }
}
