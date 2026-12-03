package com.undercontroll.domain.exception;

public class InvalidTicketException extends RuntimeException {
    public static final String CODE = "VALIDATION_ERROR";

    public InvalidTicketException(String message) {
        super(message);
    }
}
