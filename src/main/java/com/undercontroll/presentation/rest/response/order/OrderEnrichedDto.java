package com.undercontroll.presentation.rest.response.order;

import com.undercontroll.presentation.rest.response.orderitem.OrderItemDto;
import com.undercontroll.presentation.rest.response.user.UserDto;
import com.undercontroll.application.dto.order.ApprovalDecision;
import com.undercontroll.application.dto.order.OrderActor;
import com.undercontroll.application.dto.order.OrderOutcome;
import com.undercontroll.application.dto.order.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

public record OrderEnrichedDto(
        Integer id,
        UserDto user,
        List<OrderItemDto> appliances,
        List<OrderPartDto> parts,
        Double partsTotal,
        Double laborTotal,
        Double discount,
        Double totalValue,
        String receivedAt,
        @Schema(description = "yyyy-MM-dd") String deadline,
        String nf,
        boolean haveReturnGuarantee,
        String customerDescription,
        String technicalDescription,
        OrderStatus status,
        String updatedAt,
        OrderOutcome outcome,
        @Schema(description = "Public page for the customer; null until a link or budget is sent") String trackingUrl,
        Instant budgetSentAt,
        Double budgetTotal,
        ApprovalDecision approvalDecision,
        Instant decidedAt,
        OrderActor decidedVia,
        Instant completedAt,
        Instant deliveredAt,
        @Schema(description = "Only on single-order responses; null in lists") List<OrderStatusEventDto> statusHistory,
        @Schema(description = "Only on single-order responses; null in lists") List<OrderPhotoDto> photos
) {
}
