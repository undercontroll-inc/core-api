package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.CreateTrackingLinkResult;

public interface CreateTrackingLinkUseCase {

    CreateTrackingLinkResult execute(Integer orderId);

}
