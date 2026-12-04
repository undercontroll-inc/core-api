package com.undercontroll.domain.exception;

public class InvalidTranscriptionException extends BusinessException {

    public static final String CODE = "TRANSCRIPTION_INVALID";

    public InvalidTranscriptionException(String message) {
        super(message);
    }
}
