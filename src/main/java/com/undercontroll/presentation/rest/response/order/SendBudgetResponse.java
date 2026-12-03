package com.undercontroll.presentation.rest.response.order;



public record SendBudgetResponse(String trackingUrl, String whatsappText, OrderEnrichedDto order) {
}
