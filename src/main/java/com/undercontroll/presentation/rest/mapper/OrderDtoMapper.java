package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.application.dto.order.CreateOrderCommand;
import com.undercontroll.presentation.rest.request.order.CreateOrderRequest;
import com.undercontroll.application.dto.order.CreateTrackingLinkResult;
import com.undercontroll.presentation.rest.response.order.GetAllOrdersResponse;
import com.undercontroll.application.dto.order.GetOrdersResult;
import com.undercontroll.presentation.rest.response.order.LabelReadingResponse;
import com.undercontroll.presentation.rest.response.order.OrderEnrichedDto;
import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.presentation.rest.response.order.OrderPhotoDto;
import com.undercontroll.application.dto.order.OrderPhotoOutput;
import com.undercontroll.presentation.rest.response.order.OrderStatusEventDto;
import com.undercontroll.presentation.rest.response.order.PublicOrderDto;
import com.undercontroll.application.dto.order.PublicOrderView;
import com.undercontroll.presentation.rest.response.order.SendBudgetResponse;
import com.undercontroll.application.dto.order.SendOrderBudgetResult;
import com.undercontroll.presentation.rest.response.order.TrackingLinkResponse;
import com.undercontroll.application.dto.order.UpdateOrderAppliance;
import com.undercontroll.application.dto.order.UpdateOrderCommand;
import com.undercontroll.presentation.rest.request.order.UpdateOrderRequest;
import com.undercontroll.presentation.rest.request.orderitem.UpdateOrderItemDto;
import com.undercontroll.application.dto.order.ReadApplianceLabelResult;
import com.undercontroll.application.dto.order.OrderStatusEventResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {UserDtoMapper.class, OrderItemDtoMapper.class, ComponentPartDtoMapper.class}
)
public interface OrderDtoMapper {

    OrderEnrichedDto toDto(OrderOutput output);

    GetAllOrdersResponse toResponse(GetOrdersResult output);

    CreateOrderCommand toInput(CreateOrderRequest request);

    UpdateOrderCommand toInput(UpdateOrderRequest request);

    @Mapping(target = "volt", source = "voltage")
    @Mapping(target = "series", source = "serial")
    UpdateOrderAppliance toAppliance(UpdateOrderItemDto dto);

    SendBudgetResponse toResponse(SendOrderBudgetResult output);

    TrackingLinkResponse toResponse(CreateTrackingLinkResult output);

    OrderPhotoDto toDto(OrderPhotoOutput output);

    OrderStatusEventDto toDto(OrderStatusEventResult event);

    PublicOrderDto toDto(PublicOrderView view);

    default LabelReadingResponse toResponse(ReadApplianceLabelResult reading) {
        return new LabelReadingResponse(reading.isLabel(), reading.type(), reading.brand(), reading.model(),
                reading.serial(), reading.voltage(), reading.confidence());
    }
}
