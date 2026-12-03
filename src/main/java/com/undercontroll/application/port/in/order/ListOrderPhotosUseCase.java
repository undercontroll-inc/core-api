package com.undercontroll.application.port.in.order;

import java.util.List;
import com.undercontroll.application.dto.order.OrderPhotoOutput;

public interface ListOrderPhotosUseCase {

    List<OrderPhotoOutput> execute(Integer orderId);
}
