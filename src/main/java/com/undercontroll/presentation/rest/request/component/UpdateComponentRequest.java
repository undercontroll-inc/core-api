package com.undercontroll.presentation.rest.request.component;



public record UpdateComponentRequest(
        String item,
        String description,
        String brand,
        Double price,
        String supplier,
        String category
) {
}
