package com.undercontroll.domain.model.order;

import com.undercontroll.domain.model.Demand;
import com.undercontroll.domain.model.User;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private Integer id;
    private List<OrderItem> orderItems;
    private List<Demand> demands;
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

    public void addOrderItem(OrderItem orderItem) {
        this.orderItems.add(orderItem);
    }

    public void removeOrderItem(OrderItem orderItem) {
        this.orderItems.remove(orderItem);
    }

    public void addDemand(Demand demand) {
        this.demands.add(demand);
    }

    public void removeDemand(Demand demand) {
        this.demands.remove(demand);
    }

    public Double calculateLaborTotal() {
        return this.getOrderItems().stream().mapToDouble(item -> item.getLaborValue() == null ? 0.0 : item.getLaborValue()).sum();
    }

    public Double calculatePartsTotal() {
        return this.demands.stream().filter(d -> d.getQuantity() != null && d.getComponent() != null && d.getComponent().getPrice() != null).mapToDouble(d -> d.getQuantity() * d.getComponent().getPrice()).sum();
    }

    public Double calculateTotal() {
        return this.calculatePartsTotal() + this.calculateLaborTotal() - (this.discount == null ? 0.0 : this.discount);
    }

    public void recalculateTotal() {
        this.total = calculateTotal();
    }

    static List<OrderItem> defaultOrderItems() {
        return new ArrayList<>();
    }

    static List<Demand> defaultDemands() {
        return new ArrayList<>();
    }

    public static OrderBuilder builder() {
        return new OrderBuilder();
    }

    public Integer getId() {
        return this.id;
    }

    public List<OrderItem> getOrderItems() {
        return this.orderItems;
    }

    public List<Demand> getDemands() {
        return this.demands;
    }

    public User getUser() {
        return this.user;
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public Double getTotal() {
        return this.total;
    }

    public Double getDiscount() {
        return this.discount;
    }

    public boolean isFabricGuarantee() {
        return this.fabricGuarantee;
    }

    public boolean isReturnGuarantee() {
        return this.returnGuarantee;
    }

    public String getCustomerDescription() {
        return this.customerDescription;
    }

    public String getTechnicalDescription() {
        return this.technicalDescription;
    }

    public String getNf() {
        return this.nf;
    }

    public Date getDate() {
        return this.date;
    }

    public String getStore() {
        return this.store;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public LocalDate getReceived_at() {
        return this.received_at;
    }

    public LocalDate getDeadline() {
        return this.deadline;
    }

    public OrderOutcome getOutcome() {
        return this.outcome;
    }

    public Instant getCompletedAt() {
        return this.completedAt;
    }

    public Instant getDeliveredAt() {
        return this.deliveredAt;
    }

    public String getTrackingToken() {
        return this.trackingToken;
    }

    public Instant getBudgetSentAt() {
        return this.budgetSentAt;
    }

    public Double getBudgetLaborTotal() {
        return this.budgetLaborTotal;
    }

    public Double getBudgetPartsTotal() {
        return this.budgetPartsTotal;
    }

    public Double getBudgetDiscount() {
        return this.budgetDiscount;
    }

    public Double getBudgetTotal() {
        return this.budgetTotal;
    }

    public ApprovalDecision getApprovalDecision() {
        return this.approvalDecision;
    }

    public Instant getDecidedAt() {
        return this.decidedAt;
    }

    public OrderActor getDecidedVia() {
        return this.decidedVia;
    }

    public Long getVersion() {
        return this.version;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setOrderItems(final List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    public void setDemands(final List<Demand> demands) {
        this.demands = demands;
    }

    public void setUser(final User user) {
        this.user = user;
    }

    public void setStatus(final OrderStatus status) {
        this.status = status;
    }

    public void setTotal(final Double total) {
        this.total = total;
    }

    public void setDiscount(final Double discount) {
        this.discount = discount;
    }

    public void setFabricGuarantee(final boolean fabricGuarantee) {
        this.fabricGuarantee = fabricGuarantee;
    }

    public void setReturnGuarantee(final boolean returnGuarantee) {
        this.returnGuarantee = returnGuarantee;
    }

    public void setCustomerDescription(final String customerDescription) {
        this.customerDescription = customerDescription;
    }

    public void setTechnicalDescription(final String technicalDescription) {
        this.technicalDescription = technicalDescription;
    }

    public void setNf(final String nf) {
        this.nf = nf;
    }

    public void setDate(final Date date) {
        this.date = date;
    }

    public void setStore(final String store) {
        this.store = store;
    }

    public void setUpdatedAt(final LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setReceived_at(final LocalDate received_at) {
        this.received_at = received_at;
    }

    public void setDeadline(final LocalDate deadline) {
        this.deadline = deadline;
    }

    public void setOutcome(final OrderOutcome outcome) {
        this.outcome = outcome;
    }

    public void setCompletedAt(final Instant completedAt) {
        this.completedAt = completedAt;
    }

    public void setDeliveredAt(final Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public void setTrackingToken(final String trackingToken) {
        this.trackingToken = trackingToken;
    }

    public void setBudgetSentAt(final Instant budgetSentAt) {
        this.budgetSentAt = budgetSentAt;
    }

    public void setBudgetLaborTotal(final Double budgetLaborTotal) {
        this.budgetLaborTotal = budgetLaborTotal;
    }

    public void setBudgetPartsTotal(final Double budgetPartsTotal) {
        this.budgetPartsTotal = budgetPartsTotal;
    }

    public void setBudgetDiscount(final Double budgetDiscount) {
        this.budgetDiscount = budgetDiscount;
    }

    public void setBudgetTotal(final Double budgetTotal) {
        this.budgetTotal = budgetTotal;
    }

    public void setApprovalDecision(final ApprovalDecision approvalDecision) {
        this.approvalDecision = approvalDecision;
    }

    public void setDecidedAt(final Instant decidedAt) {
        this.decidedAt = decidedAt;
    }

    public void setDecidedVia(final OrderActor decidedVia) {
        this.decidedVia = decidedVia;
    }

    public void setVersion(final Long version) {
        this.version = version;
    }

    public void setCreatedAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Order(final Integer id, final List<OrderItem> orderItems, final List<Demand> demands, final User user, final OrderStatus status, final Double total, final Double discount, final boolean fabricGuarantee, final boolean returnGuarantee, final String customerDescription, final String technicalDescription, final String nf, final Date date, final String store, final LocalDateTime updatedAt, final LocalDate received_at, final LocalDate deadline, final OrderOutcome outcome, final Instant completedAt, final Instant deliveredAt, final String trackingToken, final Instant budgetSentAt, final Double budgetLaborTotal, final Double budgetPartsTotal, final Double budgetDiscount, final Double budgetTotal, final ApprovalDecision approvalDecision, final Instant decidedAt, final OrderActor decidedVia, final Long version, final LocalDateTime createdAt) {
        this.id = id;
        this.orderItems = orderItems;
        this.demands = demands;
        this.user = user;
        this.status = status;
        this.total = total;
        this.discount = discount;
        this.fabricGuarantee = fabricGuarantee;
        this.returnGuarantee = returnGuarantee;
        this.customerDescription = customerDescription;
        this.technicalDescription = technicalDescription;
        this.nf = nf;
        this.date = date;
        this.store = store;
        this.updatedAt = updatedAt;
        this.received_at = received_at;
        this.deadline = deadline;
        this.outcome = outcome;
        this.completedAt = completedAt;
        this.deliveredAt = deliveredAt;
        this.trackingToken = trackingToken;
        this.budgetSentAt = budgetSentAt;
        this.budgetLaborTotal = budgetLaborTotal;
        this.budgetPartsTotal = budgetPartsTotal;
        this.budgetDiscount = budgetDiscount;
        this.budgetTotal = budgetTotal;
        this.approvalDecision = approvalDecision;
        this.decidedAt = decidedAt;
        this.decidedVia = decidedVia;
        this.version = version;
        this.createdAt = createdAt;
    }

    public Order() {
        this.orderItems = Order.defaultOrderItems();
        this.demands = Order.defaultDemands();
    }
}
