package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.model.order.OrderPhotoKind;
import com.undercontroll.domain.storage.UploadTicket;

public interface RequestOrderPhotoUploadUseCase {

    UploadTicket execute(Input input);

    record Input(Integer orderId, OrderPhotoKind kind, String contentType, Long sizeBytes) {
    }
}
