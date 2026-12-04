package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.RequestOrderPhotoUploadCommand;
import com.undercontroll.application.dto.storage.UploadTicket;

public interface RequestOrderPhotoUploadUseCase {

    UploadTicket execute(RequestOrderPhotoUploadCommand input);

}
