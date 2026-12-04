package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.RequestOrderPhotoUploadCommand;
import com.undercontroll.application.port.in.order.RequestOrderPhotoUploadUseCase;
import com.undercontroll.application.usecase.storage.StorageUploadService;
import com.undercontroll.domain.exception.InvalidOrderPhotoException;
import com.undercontroll.domain.exception.OrderPhotoLimitException;
import com.undercontroll.domain.model.order.OrderPhoto;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.repository.UploadIntentRepository;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.application.dto.storage.UploadTicket;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RequestOrderPhotoUploadService implements RequestOrderPhotoUploadUseCase {

    private final OrderAccess orderAccess;
    private final OrderPhotoRepository photos;
    private final UploadIntentRepository intents;
    private final StorageUploadService uploads;
    private final Clock clock;

    @Override
    public UploadTicket execute(RequestOrderPhotoUploadCommand input) {
        orderAccess.require(input.orderId());
        if (input.kind() == null) {
            throw new InvalidOrderPhotoException("Informe o tipo da foto: LABEL, DEVICE ou DAMAGE");
        }
        String reference = String.valueOf(input.orderId());
        long used = photos.countByOrderId(input.orderId())
                + intents.countPending(StorageArea.ORDER_PHOTOS, reference, clock.instant());
        if (used >= OrderPhoto.MAX_PER_ORDER) {
            throw new OrderPhotoLimitException(OrderPhoto.MAX_PER_ORDER);
        }
        return uploads.request(StorageArea.ORDER_PHOTOS, input.contentType(), input.sizeBytes(), null,
                reference, input.kind().name());
    }
}
