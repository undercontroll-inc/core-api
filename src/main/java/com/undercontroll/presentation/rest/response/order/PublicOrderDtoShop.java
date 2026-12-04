package com.undercontroll.presentation.rest.response.order;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "Shop")
public record PublicOrderDtoShop(String name, String phone, String whatsappUrl, String address, String hours) {
}
