package com.undercontroll.presentation.rest.request.demand;



public record CreateDemandRequest(
        Integer componentPartId,
        Long quantity
) {
}
