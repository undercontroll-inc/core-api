package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.CreateTrackingLinkResult;
import com.undercontroll.application.port.in.order.CreateTrackingLinkUseCase;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderMessages;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateTrackingLinkService implements CreateTrackingLinkUseCase {

    private final OrderLifecycleService lifecycle;
    private final OrderRepository orderGateway;
    private final ShopProfile shopProfile;

    @Override
    public CreateTrackingLinkResult execute(Integer orderId) {
        Order tokenized = lifecycle.ensureTrackingToken(orderId);
        Order order = orderGateway.findById(tokenized.getId()).orElse(tokenized);
        String url = shopProfile.trackingUrl(order.getTrackingToken());
        return new CreateTrackingLinkResult(url, OrderMessages.whatsapp(order, url));
    }
}
