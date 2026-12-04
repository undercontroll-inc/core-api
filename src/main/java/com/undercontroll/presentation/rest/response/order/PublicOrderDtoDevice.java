package com.undercontroll.presentation.rest.response.order;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "Device")
public record PublicOrderDtoDevice(String type, String brand, String model) {
}
