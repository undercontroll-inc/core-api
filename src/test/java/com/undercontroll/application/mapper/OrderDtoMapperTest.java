package com.undercontroll.application.mapper;

import com.undercontroll.presentation.rest.mapper.OrderDtoMapperImpl;

import com.undercontroll.presentation.rest.mapper.UserDtoMapperImpl;

import com.undercontroll.presentation.rest.mapper.ComponentPartDtoMapperImpl;

import com.undercontroll.presentation.rest.mapper.OrderItemDtoMapperImpl;

import com.undercontroll.application.dto.order.CreateOrderAppliance;
import com.undercontroll.application.dto.order.CreateOrderCommand;
import com.undercontroll.presentation.rest.request.order.CreateOrderRequest;
import com.undercontroll.presentation.rest.response.order.GetAllOrdersResponse;
import com.undercontroll.application.dto.order.GetOrdersResult;
import com.undercontroll.presentation.rest.response.order.OrderEnrichedDto;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.OrderPartInput;
import com.undercontroll.application.dto.order.OrderPartOutput;
import com.undercontroll.presentation.rest.request.order.PartDto;
import com.undercontroll.application.dto.order.UpdateOrderAppliance;
import com.undercontroll.application.dto.order.UpdateOrderCommand;
import com.undercontroll.presentation.rest.request.order.UpdateOrderRequest;
import com.undercontroll.presentation.rest.request.orderitem.OrderItemCreateOrderRequest;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;
import com.undercontroll.presentation.rest.request.orderitem.UpdateOrderItemDto;
import com.undercontroll.application.dto.user.UserOutput;
import com.undercontroll.domain.model.auth.UserType;
import com.undercontroll.application.dto.order.OrderStatus;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import com.undercontroll.presentation.rest.mapper.OrderDtoMapper;

@SpringJUnitConfig(classes = {
        OrderDtoMapperImpl.class,
        UserDtoMapperImpl.class,
        OrderItemDtoMapperImpl.class,
        ComponentPartDtoMapperImpl.class
})
class OrderDtoMapperTest {

    @Autowired
    private OrderDtoMapper mapper;

    private static OrderOutput order() {
        return new OrderOutput(
                7,
                new UserOutput(3, "Ana", "ana@x.com", "Souza", "Rua 1", "123", "01000-000", "1199", null, true, false, false, com.undercontroll.application.dto.user.UserType.CUSTOMER),
                List.of(new OrderItemOutput(1, null, "X1", "TV", "LG", "220V", "SN1", 80.0, null)),
                List.of(new OrderPartOutput(5, "Capacitor", "desc", "Epcos", 2.5, 10L, "Loja", "Elétrica", 1L)),
                2.5,
                80.0,
                0.0,
                82.5,
                "2026-01-10",
                null,
                "NF-1",
                true,
                "Não gela",
                null,
                OrderStatus.RECEIVED,
                null,
                null, null, null, null, null, null, null, null, null, null, null);
    }

    @Test
    @DisplayName("maps the order output tree to the enriched DTO")
    void toDto() {
        OrderEnrichedDto dto = mapper.toDto(order());

        assertEquals(7, dto.id());
        assertEquals("ana@x.com", dto.user().email());
        assertEquals("01000-000", dto.user().CEP());
        assertEquals("LG", dto.appliances().get(0).brand());
        assertEquals("Capacitor", dto.parts().get(0).item());
        assertEquals(82.5, dto.totalValue());
        assertEquals("Não gela", dto.customerDescription());
        assertNull(dto.technicalDescription());
        assertEquals(OrderStatus.RECEIVED, dto.status());
    }

    @Test
    @DisplayName("maps paginated orders")
    void toResponse() {
        GetAllOrdersResponse response = mapper.toResponse(new GetOrdersResult(List.of(order()), 1L, 1, 0, 10));

        assertEquals(1, response.data().size());
        assertEquals(1L, response.totalElements());
        assertEquals(10, response.size());
    }

    @Test
    @DisplayName("maps create and update requests to port inputs")
    void toInput() {
        CreateOrderCommand create = mapper.toInput(new CreateOrderRequest(
                1,
                List.of(new OrderItemCreateOrderRequest("TV", "LG", "X1", "220V", "SN1", 50.0)),
                List.of(new PartDto(5, 2)),
                0.0, "10/01/2026", null, "Não gela", "Compressor", "PENDING", true, false, "NF-1"
        ));
        UpdateOrderCommand update = mapper.toInput(new UpdateOrderRequest(
                null,
                List.of(new UpdateOrderItemDto(9, "TV", "LG", "X1", "220V", "SN1", 70.0)),
                List.of(new PartDto(5, 0)),
                null,
                "Trocado"
        ));

        assertEquals(new CreateOrderAppliance("TV", "LG", "X1", "220V", "SN1", 50.0), create.appliances().get(0));
        assertEquals(new OrderPartInput(5, 2), create.parts().get(0));
        assertEquals("NF-1", create.nf());
        assertEquals(new UpdateOrderAppliance(9, "TV", "LG", "X1", "220V", "SN1", 70.0), update.appliances().get(0));
        assertEquals("Trocado", update.technicalDescription());
    }
}
