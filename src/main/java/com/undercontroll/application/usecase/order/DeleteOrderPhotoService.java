package com.undercontroll.application.usecase.order;

import com.undercontroll.application.port.in.order.DeleteOrderPhotoUseCase;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.exception.OrderPhotoNotFoundException;
import com.undercontroll.domain.model.order.OrderPhoto;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.model.storage.StorageArea;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteOrderPhotoService implements DeleteOrderPhotoUseCase {

    private final OrderPhotoRepository photos;
    private final ObjectStorageGateway storage;

    @Override
    public void execute(Integer orderId, Long photoId) {
        OrderPhoto photo = photos.findById(orderId, photoId).orElseThrow(() -> new OrderPhotoNotFoundException(photoId));
        photos.delete(photo.id());
        storage.delete(StorageArea.ORDER_PHOTOS, photo.storageKey());
    }
}
