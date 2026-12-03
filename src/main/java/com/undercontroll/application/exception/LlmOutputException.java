package com.undercontroll.application.exception;



public class LlmOutputException extends RuntimeException {

    public LlmOutputException(String message) {
        super(message);
    }
}
