package com.undercontroll.presentation.rest.response.order;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "Budget")
public record PublicOrderDtoBudget(Double laborTotal, Double partsTotal, Double discount, Double total, String warranty) {
}
