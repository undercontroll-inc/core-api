package com.undercontroll.application.port.in.order;

import java.util.UUID;
import com.undercontroll.application.dto.order.OrderPhotoOutput;

public interface CompleteOrderPhotoUploadUseCase {

    OrderPhotoOutput execute(Integer orderId, UUID uploadId);
}
