package com.undercontroll.application.dto.order;

public enum ApprovalDecision {
    PENDING, APPROVED, DECLINED;

    public static ApprovalDecision fromDomain(com.undercontroll.domain.model.order.ApprovalDecision value) {
        return value == null ? null : valueOf(value.name());
    }

    public com.undercontroll.domain.model.order.ApprovalDecision toDomain() {
        return com.undercontroll.domain.model.order.ApprovalDecision.valueOf(name());
    }
}
