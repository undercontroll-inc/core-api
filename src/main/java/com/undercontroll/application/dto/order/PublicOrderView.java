package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;
import java.util.List;

public record PublicOrderView(
        String token,
        Integer orderNumber,
        String customerFirstName,
        PublicOrderViewDevice device,
        OrderStatus status,
        String statusLabel,
        OrderOutcome outcome,
        List<PublicOrderViewTimelineEntry> timeline,
        String devicePhotoUrl,
        PublicOrderViewBudget budget,
        ApprovalDecision approvalDecision,
        Instant decidedAt,
        boolean canDecide,
        PublicOrderViewShop shop
) {

}
