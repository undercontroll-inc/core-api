package com.undercontroll.domain.usecase.order;

import com.undercontroll.domain.model.order.ApprovalDecision;

public interface DecidePublicOrderPort {

    PublicOrderView execute(String token, ApprovalDecision decision);
}
