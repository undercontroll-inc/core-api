package com.undercontroll.domain.exception;

public class InvalidDemandException extends BusinessException {
    public static final String CODE = "DEMAND_INVALID";

    public InvalidDemandException(String message) {
        super(message);
    }
}
