package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.PublicOrderView;

public interface GetPublicOrderUseCase {

    PublicOrderView execute(String token);
}
