package com.undercontroll.application.usecase.order;

import com.undercontroll.application.dto.order.GetOrdersResult;
import com.undercontroll.application.port.in.order.GetOrdersUseCase;
import com.undercontroll.application.port.out.CurrentUserAdminGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.exception.UnauthorizedOrderOperationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetOrdersService implements GetOrdersUseCase {

    private final OrderListingQuery orderListingQuery;
    private final CurrentUserAdminGateway currentUserAdminPort;
    private final CurrentUserIdGateway currentUserIdPort;

    @Override
    public GetOrdersResult execute(Integer userId, Integer page, Integer size) {
        boolean administrator = currentUserAdminPort.isAdministrator();
        if (!administrator) {
            requireOwnOrders(userId);
        }
        return orderListingQuery.list(userId, page, size, administrator);
    }

    private void requireOwnOrders(Integer userId) {
        if (userId == null || !userId.equals(currentUserIdPort.require())) {
            throw new UnauthorizedOrderOperationException("Customers can only list their own orders");
        }
    }
}
