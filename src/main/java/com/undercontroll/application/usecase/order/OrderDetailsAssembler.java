package com.undercontroll.application.usecase.order;

import com.undercontroll.domain.repository.OrderPhotoRepository;
import com.undercontroll.domain.repository.OrderStatusEventRepository;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderPhoto;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.OrderPhotoOutput;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderDetailsAssembler {

    private final OrderStatusEventRepository statusEvents;
    private final OrderPhotoRepository photos;
    private final ObjectStorageGateway storage;
    private final ShopProfile shopProfile;

    public OrderOutput summary(Order order, boolean includeTechnical) {
        return OrderOutput.from(order, includeTechnical, shopProfile);
    }

    public OrderOutput detail(Order order, boolean includeTechnical) {
        return summary(order, includeTechnical).withDetails(
                statusEvents.findByOrderId(order.getId()),
                photos(order.getId())
        );
    }

    public List<OrderPhotoOutput> photos(Integer orderId) {
        return photos.findByOrderId(orderId).stream().map(this::photo).toList();
    }

    public OrderPhotoOutput photo(OrderPhoto photo) {
        return new OrderPhotoOutput(photo.id(), com.undercontroll.application.dto.order.OrderPhotoKind.fromDomain(photo.kind()), storage.presignRead(StorageArea.ORDER_PHOTOS, photo.storageKey()),
                photo.createdAt());
    }
}
