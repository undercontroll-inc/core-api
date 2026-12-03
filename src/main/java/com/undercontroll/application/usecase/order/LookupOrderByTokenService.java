package com.undercontroll.application.usecase.order;

import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.TrackingTokens;
import com.undercontroll.application.port.in.order.LookupOrderByTokenUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LookupOrderByTokenService implements LookupOrderByTokenUseCase {

    private final OrderRepository orderGateway;

    @Override
    public Integer execute(String token) {
        if (!TrackingTokens.wellFormed(token)) {
            throw new OrderNotFoundException("No order for this tracking token");
        }
        return orderGateway.findByTrackingToken(token)
                .map(Order::getId)
                .orElseThrow(() -> new OrderNotFoundException("No order for this tracking token"));
    }
}
