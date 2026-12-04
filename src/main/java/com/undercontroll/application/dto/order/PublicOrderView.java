package com.undercontroll.application.dto.order;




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
