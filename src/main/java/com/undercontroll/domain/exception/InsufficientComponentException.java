package com.undercontroll.domain.exception;



public class InsufficientComponentException extends BusinessException {
    public static final String CODE = "ORDER_INSUFFICIENT_COMPONENT_STOCK";

    public InsufficientComponentException(String message) {
        super(message);
    }
}
