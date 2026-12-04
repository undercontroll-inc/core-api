package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.OrderPhotoOutput;
import com.undercontroll.application.port.in.order.ListOrderPhotosUseCase;
import com.undercontroll.domain.repository.OrderPhotoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListOrderPhotosService implements ListOrderPhotosUseCase {

    private final OrderAccess orderAccess;
    private final OrderPhotoRepository photos;
    private final OrderDetailsAssembler assembler;

    @Override
    public List<OrderPhotoOutput> execute(Integer orderId) {
        orderAccess.require(orderId);
        return assembler.photos(orderId);
    }
}
