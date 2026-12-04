package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.OrderPhotoOutput;
import com.undercontroll.application.port.in.order.CompleteOrderPhotoUploadUseCase;
import com.undercontroll.application.usecase.storage.StorageUploadService;
import com.undercontroll.domain.exception.OrderPhotoLimitException;
import com.undercontroll.domain.model.order.OrderPhoto;
import com.undercontroll.domain.model.order.OrderPhotoKind;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.model.storage.UploadIntent;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompleteOrderPhotoUploadService implements CompleteOrderPhotoUploadUseCase {

    private final OrderAccess orderAccess;
    private final OrderPhotoRepository photos;
    private final StorageUploadService uploads;
    private final OrderDetailsAssembler assembler;
    private final Clock clock;

    @Override
    public OrderPhotoOutput execute(Integer orderId, UUID uploadId) {
        orderAccess.require(orderId);
        UploadIntent upload = uploads.complete(uploadId, StorageArea.ORDER_PHOTOS, String.valueOf(orderId));
        OrderPhoto photo = photos.findByStorageKey(upload.objectKey()).orElseGet(() -> {
            if (photos.countByOrderId(orderId) >= OrderPhoto.MAX_PER_ORDER) {
                throw new OrderPhotoLimitException(OrderPhoto.MAX_PER_ORDER);
            }
            OrderPhoto saved = photos.save(new OrderPhoto(null, orderId, OrderPhotoKind.valueOf(upload.kind()),
                    upload.objectKey(), upload.contentType(), upload.sizeBytes(), clock.instant()));
            log.info("Order photo added orderId={} photoId={} kind={}", orderId, saved.id(), saved.kind());
            return saved;
        });
        return assembler.photo(photo);
    }
}
