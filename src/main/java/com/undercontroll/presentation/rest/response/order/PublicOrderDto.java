package com.undercontroll.presentation.rest.response.order;

import com.undercontroll.application.dto.order.ApprovalDecision;
import com.undercontroll.application.dto.order.OrderOutcome;
import com.undercontroll.application.dto.order.OrderStatus;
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
