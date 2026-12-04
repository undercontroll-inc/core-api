package com.undercontroll.domain.exception;

public class OrderItemNotFoundException extends BusinessException {
    public static final String CODE = "ORDER_ITEM_NOT_FOUND";

    public OrderItemNotFoundException(String message) {
        super(message);
    }
}