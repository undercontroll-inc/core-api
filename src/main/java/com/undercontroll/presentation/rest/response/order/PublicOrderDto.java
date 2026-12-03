package com.undercontroll.presentation.rest.response.order;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;
import java.util.List;

public record PublicOrderDto(
        Integer orderNumber,
        String customerFirstName,
        PublicOrderDtoDevice device,
        OrderStatus status,
        String statusLabel,
        OrderOutcome outcome,
        List<PublicOrderDtoTimelineEntry> timeline,
        String devicePhotoUrl,
        PublicOrderDtoBudget budget,
        ApprovalDecision approvalDecision,
        Instant decidedAt,
        boolean canDecide,
        PublicOrderDtoShop shop
) {

}
