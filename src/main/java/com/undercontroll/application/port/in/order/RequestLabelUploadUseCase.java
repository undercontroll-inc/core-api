package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.storage.UploadTicket;

public interface RequestLabelUploadUseCase {

    UploadTicket execute(String contentType, Long sizeBytes);
}
