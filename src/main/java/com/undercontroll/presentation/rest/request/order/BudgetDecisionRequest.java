package com.undercontroll.presentation.rest.request.order;

import com.undercontroll.application.dto.order.ApprovalDecision;
import io.swagger.v3.oas.annotations.media.Schema;

public record BudgetDecisionRequest(
        @Schema(allowableValues = {"APPROVED", "DECLINED"}) ApprovalDecision decision,
        String note
) {
}
