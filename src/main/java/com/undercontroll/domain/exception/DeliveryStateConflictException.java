package com.undercontroll.domain.exception;

public class DeliveryStateConflictException extends RuntimeException {
    public static final String CODE = "DELIVERY_STATE_CONFLICT";

    public DeliveryStateConflictException(String message) {
        super(message);
    }
}
