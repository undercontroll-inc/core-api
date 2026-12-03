package com.undercontroll.domain.exception;

public class InvalidNfeXmlException extends BusinessException {

    public InvalidNfeXmlException(String message) {
        super(message);
    }

    public InvalidNfeXmlException(String message, Throwable cause) {
        super(message, cause);
    }
}
