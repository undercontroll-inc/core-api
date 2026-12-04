package com.undercontroll.domain.exception;

public class InvalidComponentCreationException extends BusinessException {
    public static final String CODE = "COMPONENT_CREATE_INVALID";

    public InvalidComponentCreationException(String message) {
        super(message);
    }
}
