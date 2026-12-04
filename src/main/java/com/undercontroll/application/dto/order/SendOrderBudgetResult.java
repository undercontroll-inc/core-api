package com.undercontroll.application.dto.order;

public record SendOrderBudgetResult(String trackingUrl, String whatsappText, OrderOutput order) {
}
