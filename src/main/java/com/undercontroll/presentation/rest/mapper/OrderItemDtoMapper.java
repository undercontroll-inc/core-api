package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.application.dto.orderitem.CreateOrderItemCommand;
import com.undercontroll.presentation.rest.request.orderitem.CreateOrderItemRequest;
import com.undercontroll.presentation.rest.response.orderitem.OrderItemDto;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;
import com.undercontroll.application.dto.orderitem.UpdateOrderItemCommand;
import com.undercontroll.presentation.rest.request.orderitem.UpdateOrderItemRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderItemDtoMapper {

    @Mapping(target = "voltage", source = "volt")
    @Mapping(target = "serial", source = "series")
    OrderItemDto toDto(OrderItemOutput output);

    @Mapping(target = "volt", source = "voltage")
    @Mapping(target = "series", source = "serial")
    CreateOrderItemCommand toInput(CreateOrderItemRequest request);

    @Mapping(target = "volt", source = "voltage")
    @Mapping(target = "series", source = "serial")
    UpdateOrderItemCommand toInput(UpdateOrderItemRequest request);
}
