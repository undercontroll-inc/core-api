package com.undercontroll.application.usecase.order;

import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.model.order.OrderMessages;
import com.undercontroll.application.port.in.order.SendOrderBudgetUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendOrderBudgetService implements SendOrderBudgetUseCase {

    private final OrderLifecycleService lifecycle;
    private final OrderDetailsAssembler assembler;
    private final OrderRepository orderGateway;
    private final ShopProfile shopProfile;

    @Override
    public Output execute(Integer orderId) {
        Order sent = lifecycle.transition(orderId, OrderStatus.AWAITING_APPROVAL, null, OrderActor.SHOP, null);
        Order order = orderGateway.findById(sent.getId()).orElse(sent);
        String url = shopProfile.trackingUrl(order.getTrackingToken());
        return new Output(url, OrderMessages.whatsapp(order, url), assembler.detail(order, true));
    }
}
