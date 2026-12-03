package com.undercontroll.domain.model.order;

import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.User;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public final class OrderBuilder {
    private Integer id;
    private boolean orderItemsSet;
    private List<OrderItem> orderItemsValue;
    private boolean demandsSet;
    private List<Demand> demandsValue;
    private User user;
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

    OrderBuilder() {
    }

    public OrderBuilder id(final Integer id) {
        this.id = id;
        return this;
    }

    public OrderBuilder orderItems(final List<OrderItem> orderItems) {
        this.orderItemsValue = orderItems;
        orderItemsSet = true;
        return this;
    }

    public OrderBuilder demands(final List<Demand> demands) {
        this.demandsValue = demands;
        demandsSet = true;
        return this;
    }

    public OrderBuilder user(final User user) {
        this.user = user;
        return this;
    }

    public OrderBuilder status(final OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderBuilder total(final Double total) {
        this.total = total;
        return this;
    }

    public OrderBuilder discount(final Double discount) {
        this.discount = discount;
        return this;
    }

    public OrderBuilder fabricGuarantee(final boolean fabricGuarantee) {
        this.fabricGuarantee = fabricGuarantee;
        return this;
    }

    public OrderBuilder returnGuarantee(final boolean returnGuarantee) {
        this.returnGuarantee = returnGuarantee;
        return this;
    }

    public OrderBuilder customerDescription(final String customerDescription) {
        this.customerDescription = customerDescription;
        return this;
    }

    public OrderBuilder technicalDescription(final String technicalDescription) {
        this.technicalDescription = technicalDescription;
        return this;
    }

    public OrderBuilder nf(final String nf) {
        this.nf = nf;
        return this;
    }

    public OrderBuilder date(final Date date) {
        this.date = date;
        return this;
    }

    public OrderBuilder store(final String store) {
        this.store = store;
        return this;
    }

    public OrderBuilder updatedAt(final LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public OrderBuilder received_at(final LocalDate received_at) {
        this.received_at = received_at;
        return this;
    }

    public OrderBuilder deadline(final LocalDate deadline) {
        this.deadline = deadline;
        return this;
    }

    public OrderBuilder outcome(final OrderOutcome outcome) {
        this.outcome = outcome;
        return this;
    }

    public OrderBuilder completedAt(final Instant completedAt) {
        this.completedAt = completedAt;
        return this;
    }

    public OrderBuilder deliveredAt(final Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
        return this;
    }

    public OrderBuilder trackingToken(final String trackingToken) {
        this.trackingToken = trackingToken;
        return this;
    }

    public OrderBuilder budgetSentAt(final Instant budgetSentAt) {
        this.budgetSentAt = budgetSentAt;
        return this;
    }

    public OrderBuilder budgetLaborTotal(final Double budgetLaborTotal) {
        this.budgetLaborTotal = budgetLaborTotal;
        return this;
    }

    public OrderBuilder budgetPartsTotal(final Double budgetPartsTotal) {
        this.budgetPartsTotal = budgetPartsTotal;
        return this;
    }

    public OrderBuilder budgetDiscount(final Double budgetDiscount) {
        this.budgetDiscount = budgetDiscount;
        return this;
    }

    public OrderBuilder budgetTotal(final Double budgetTotal) {
        this.budgetTotal = budgetTotal;
        return this;
    }

    public OrderBuilder approvalDecision(final ApprovalDecision approvalDecision) {
        this.approvalDecision = approvalDecision;
        return this;
    }

    public OrderBuilder decidedAt(final Instant decidedAt) {
        this.decidedAt = decidedAt;
        return this;
    }

    public OrderBuilder decidedVia(final OrderActor decidedVia) {
        this.decidedVia = decidedVia;
        return this;
    }

    public OrderBuilder version(final Long version) {
        this.version = version;
        return this;
    }

    public OrderBuilder createdAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Order build() {
        List<OrderItem> orderItemsValue = this.orderItemsValue;
        if (!this.orderItemsSet) orderItemsValue = Order.defaultOrderItems();
        List<Demand> demandsValue = this.demandsValue;
        if (!this.demandsSet) demandsValue = Order.defaultDemands();
        return new Order(this.id, orderItemsValue, demandsValue, this.user, this.status, this.total, this.discount, this.fabricGuarantee, this.returnGuarantee, this.customerDescription, this.technicalDescription, this.nf, this.date, this.store, this.updatedAt, this.received_at, this.deadline, this.outcome, this.completedAt, this.deliveredAt, this.trackingToken, this.budgetSentAt, this.budgetLaborTotal, this.budgetPartsTotal, this.budgetDiscount, this.budgetTotal, this.approvalDecision, this.decidedAt, this.decidedVia, this.version, this.createdAt);
    }

    @Override
    public java.lang.String toString() {
        return "OrderBuilder(id=" + this.id + ", orderItemsValue=" + this.orderItemsValue + ", demandsValue=" + this.demandsValue + ", user=" + this.user + ", status=" + this.status + ", total=" + this.total + ", discount=" + this.discount + ", fabricGuarantee=" + this.fabricGuarantee + ", returnGuarantee=" + this.returnGuarantee + ", customerDescription=" + this.customerDescription + ", technicalDescription=" + this.technicalDescription + ", nf=" + this.nf + ", date=" + this.date + ", store=" + this.store + ", updatedAt=" + this.updatedAt + ", received_at=" + this.received_at + ", deadline=" + this.deadline + ", outcome=" + this.outcome + ", completedAt=" + this.completedAt + ", deliveredAt=" + this.deliveredAt + ", trackingToken=" + this.trackingToken + ", budgetSentAt=" + this.budgetSentAt + ", budgetLaborTotal=" + this.budgetLaborTotal + ", budgetPartsTotal=" + this.budgetPartsTotal + ", budgetDiscount=" + this.budgetDiscount + ", budgetTotal=" + this.budgetTotal + ", approvalDecision=" + this.approvalDecision + ", decidedAt=" + this.decidedAt + ", decidedVia=" + this.decidedVia + ", version=" + this.version + ", createdAt=" + this.createdAt + ")";
    }
}
