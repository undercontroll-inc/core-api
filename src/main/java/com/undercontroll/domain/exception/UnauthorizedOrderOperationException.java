package com.undercontroll.domain.exception;



public class UnauthorizedOrderOperationException extends BusinessException {
    public static final String CODE = "ORDER_UNAUTHORIZED";

    public UnauthorizedOrderOperationException(String message) {
        super(message);
    }
}
