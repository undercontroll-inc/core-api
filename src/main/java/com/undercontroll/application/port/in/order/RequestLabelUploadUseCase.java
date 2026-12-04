package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.storage.UploadTicket;

public interface RequestLabelUploadUseCase {

    UploadTicket execute(String contentType, Long sizeBytes);
}
