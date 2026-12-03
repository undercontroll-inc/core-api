package com.undercontroll.domain.exception;

public class TicketNotFoundException extends RuntimeException {
    public static final String CODE = "TICKET_NOT_FOUND";

    public TicketNotFoundException(String message) {
        super(message);
    }
}
