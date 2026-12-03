package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.order.CreateOrderRequest;
import com.undercontroll.application.dto.order.GetAllOrdersResponse;
import com.undercontroll.application.dto.order.OrderEnrichedDto;
import com.undercontroll.application.dto.order.UpdateOrderRequest;
import com.undercontroll.application.port.in.order.CreateOrderUseCase;
import com.undercontroll.application.port.in.order.GetOrdersUseCase;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.port.in.order.UpdateOrderUseCase;
import com.undercontroll.application.dto.order.LabelReadingResponse;
import com.undercontroll.application.dto.order.OrderPhotoDto;
import com.undercontroll.application.dto.order.OrderStatusEventDto;
import com.undercontroll.application.dto.order.PublicOrderDto;
import com.undercontroll.application.dto.order.SendBudgetResponse;
import com.undercontroll.application.dto.order.TrackingLinkResponse;
import com.undercontroll.application.dto.orderitem.UpdateOrderItemDto;
import com.undercontroll.domain.model.LabelReading;
import com.undercontroll.domain.model.OrderStatusEvent;
import com.undercontroll.application.port.in.order.CreateTrackingLinkUseCase;
import com.undercontroll.application.dto.order.OrderPhotoOutput;
import com.undercontroll.application.dto.order.PublicOrderView;
import com.undercontroll.application.port.in.order.SendOrderBudgetUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {UserDtoMapper.class, OrderItemDtoMapper.class, ComponentPartDtoMapper.class}
)
public interface OrderDtoMapper {

    OrderEnrichedDto toDto(OrderOutput output);

    GetAllOrdersResponse toResponse(GetOrdersUseCase.Output output);

    CreateOrderUseCase.Input toInput(CreateOrderRequest request);

    UpdateOrderUseCase.Input toInput(UpdateOrderRequest request);

    @Mapping(target = "volt", source = "voltage")
    @Mapping(target = "series", source = "serial")
    UpdateOrderUseCase.Appliance toAppliance(UpdateOrderItemDto dto);

    SendBudgetResponse toResponse(SendOrderBudgetUseCase.Output output);

    TrackingLinkResponse toResponse(CreateTrackingLinkUseCase.Output output);

    OrderPhotoDto toDto(OrderPhotoOutput output);

    OrderStatusEventDto toDto(OrderStatusEvent event);

    PublicOrderDto toDto(PublicOrderView view);

    default LabelReadingResponse toResponse(LabelReading reading) {
        return new LabelReadingResponse(reading.isLabel(), reading.type(), reading.brand(), reading.model(),
                reading.serial(), reading.voltage(), reading.confidence());
    }
}
