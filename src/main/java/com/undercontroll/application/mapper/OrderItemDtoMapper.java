package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.orderitem.CreateOrderItemRequest;
import com.undercontroll.application.dto.orderitem.OrderItemDto;
import com.undercontroll.application.dto.orderitem.UpdateOrderItemRequest;
import com.undercontroll.application.port.in.orderitem.CreateOrderItemUseCase;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;
import com.undercontroll.application.port.in.orderitem.UpdateOrderItemUseCase;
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
    CreateOrderItemUseCase.Input toInput(CreateOrderItemRequest request);

    @Mapping(target = "volt", source = "voltage")
    @Mapping(target = "series", source = "serial")
    UpdateOrderItemUseCase.Input toInput(UpdateOrderItemRequest request);
}
