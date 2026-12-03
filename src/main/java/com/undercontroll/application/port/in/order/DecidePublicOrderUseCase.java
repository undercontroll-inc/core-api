package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.application.dto.order.PublicOrderView;

public interface DecidePublicOrderUseCase {

    PublicOrderView execute(String token, ApprovalDecision decision);
}
