package com.undercontroll.domain.exception;

public class InvalidLabelReadingException extends BusinessException {

    public static final String CODE = "LABEL_READING_INVALID";

    public InvalidLabelReadingException(String message) {
        super(message);
    }
}
